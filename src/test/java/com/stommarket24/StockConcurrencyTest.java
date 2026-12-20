package com.stommarket24;

import com.stommarket24.domain.OrderStatus;
import com.stommarket24.domain.Product;
import com.stommarket24.repo.OrderRepository;
import com.stommarket24.repo.ProductRepository;
import com.stommarket24.service.OrderService;
import com.stommarket24.web.ApiException;
import com.stommarket24.web.Dtos.OrderLine;
import com.stommarket24.web.Dtos.OrderRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Real threads hitting the order service at the same moment. */
@SpringBootTest
@ActiveProfiles("autotest")
@AutoConfigureMockMvc
class StockConcurrencyTest {
    @Autowired OrderService orders;
    @Autowired ProductRepository products;
    @Autowired OrderRepository orderRepo;
    @Autowired MockMvc mvc;

    private Product withStock(String slug, Integer qty) {
        Product p = products.findBySlug(slug).orElseThrow();
        p.setStockQty(qty);
        return products.save(p);
    }

    private static OrderRequest order(long productId, int qty) {
        return new OrderRequest("Клиент", "+374 99 123456", null, "Smile", "AM", "Ереван", "ул. 1", null, "cash", "ru",
                List.of(new OrderLine(productId, qty)));
    }

    /** Runs all tasks released at the same instant; returns how many succeeded. */
    private int race(int threads, java.util.function.IntFunction<Runnable> task, List<Throwable> failures) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads), go = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger();
        List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            Runnable r = task.apply(i);
            fs.add(pool.submit(() -> {
                ready.countDown();
                try { go.await(); r.run(); ok.incrementAndGet(); }
                catch (Throwable t) { synchronized (failures) { failures.add(t); } }
            }));
        }
        ready.await();
        go.countDown();
        for (Future<?> f : fs) f.get(60, TimeUnit.SECONDS);
        pool.shutdown();
        return ok.get();
    }

    @Test
    void lastUnitGoesToExactlyOneBuyer() throws Exception {
        Product p = withStock("harmonize", 1);
        List<Throwable> failures = new ArrayList<>();
        int ok = race(16, i -> () -> orders.create(order(p.getId(), 1)), failures);

        assertEquals(1, ok, "only one buyer gets the last unit");
        assertEquals(15, failures.size());
        failures.forEach(t -> {
            ApiException e = assertInstanceOf(ApiException.class, t);
            assertEquals("insufficient_stock", e.getBody().get("error"));
            assertEquals(0, e.getBody().get("available"));
        });
        assertEquals(0, products.currentStock(p.getId()));
    }

    @Test
    void stockNeverGoesNegativeUnderLoad() throws Exception {
        Product p = withStock("estelite-color", 10);
        long before = orderRepo.count();
        List<Throwable> failures = new ArrayList<>();
        int[] want = new int[30];
        Random rnd = new Random(42);
        for (int i = 0; i < want.length; i++) want[i] = 1 + rnd.nextInt(3);
        race(30, i -> () -> orders.create(order(p.getId(), want[i])), failures);

        int left = products.currentStock(p.getId());
        int sold = orderRepo.findAll().stream().skip(before)
                .flatMap(o -> o.getItems().stream()).filter(it -> it.getProductId().equals(p.getId())).mapToInt(it -> it.getQty()).sum();
        assertTrue(left >= 0);
        assertEquals(10, sold + left, "every unit is either sold once or still in stock");
        failures.forEach(t -> assertInstanceOf(ApiException.class, t));
    }

    @Test
    void orderAboveStockIsRejectedWithAvailableQuantity() throws Exception {
        Product p = withStock("optishade", 2);
        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Тест","phone":"+374 99 000000","country":"AM","city":"Ереван","address":"ул. 1","clinic":"Smile",
                         "items":[{"id":%d,"qty":3}]}""".formatted(p.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("insufficient_stock"))
                .andExpect(jsonPath("$.available").value(2))
                .andExpect(jsonPath("$.requested").value(3))
                .andExpect(jsonPath("$.product_name").value(p.getNameRu()));
        assertEquals(2, products.currentStock(p.getId()), "a rejected order reserves nothing");
    }

    @Test
    void failedLineRollsBackTheWholeOrder() {
        Product a = withStock("modeling-resin", 5), b = withStock("speedex-kit", 1);
        OrderRequest r = new OrderRequest("Клиент", "+374 99 123456", null, "Smile", "AM", "Ереван", "ул. 1", null, "cash", "ru",
                List.of(new OrderLine(a.getId(), 2), new OrderLine(b.getId(), 2)));
        assertThrows(ApiException.class, () -> orders.create(r));
        assertEquals(5, products.currentStock(a.getId()), "the first line's reservation was rolled back");
        assertEquals(1, products.currentStock(b.getId()));
    }

    @Test
    void cancellingReturnsStockExactlyOnceEvenWhenClickedTwiceAtOnce() throws Exception {
        Product p = withStock("ah-temp-kit", 3);
        var created = orders.create(order(p.getId(), 2));
        assertEquals(1, products.currentStock(p.getId()));
        List<Throwable> failures = new ArrayList<>();
        race(2, i -> () -> orders.changeStatus(created.order().getId(), OrderStatus.CANCELLED, null), failures);
        assertTrue(failures.isEmpty());
        assertEquals(3, products.currentStock(p.getId()));
    }

    @Test
    void untrackedProductsStillWork() {
        Product p = withStock("ah-plus", null);
        assertNotNull(orders.create(order(p.getId(), 50)).order().getNumber());
        assertNull(products.currentStock(p.getId()));
    }
}
