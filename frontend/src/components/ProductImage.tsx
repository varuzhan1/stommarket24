import Icon from './Icon';

export default function ProductImage({ src, alt, brand, className = '' }: { src: string | null; alt: string; brand?: string; className?: string }) {
  if (src) return <img className={`pimg ${className}`} src={src} alt={alt} loading="lazy" />;
  return (
    <div className={`pimg pimg--empty ${className}`} role="img" aria-label={alt}>
      <Icon name="tooth" size={56} />
      {brand && <span>{brand}</span>}
    </div>
  );
}
