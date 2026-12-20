import { useState } from 'react';
import { imageAddress } from '../api/client';
import { CATEGORY_COLORS, CATEGORY_ICONS } from '../data/categories';

/** Addresses of the sample data that do not point to a real image */
const PLACEHOLDER_HOST = 'playnow.local';

/** True when the product has a real photo (uploaded to PlayNow or an external https address) */
export const hasPhoto = url => Boolean(url) && !url.includes(PLACEHOLDER_HOST)
  && (url.startsWith('/api/') || url.startsWith('https://'));

/**
 * Product photo. Without a photo, or when it cannot be loaded,
 * it shows the illustration of the product's category.
 */
export default function ProductImage({ category, imageUrl, alt = '', className = 'auction-card__image', style = {} }) {
  const [failed, setFailed] = useState(false);
  const color = CATEGORY_COLORS[category] || CATEGORY_COLORS.other;

  if (hasPhoto(imageUrl) && !failed) {
    return (
      <div className={`${className} product-photo`} style={{ background: color.background, ...style }}>
        <img src={imageAddress(imageUrl)} alt={alt} loading="lazy" onError={() => setFailed(true)} />
      </div>
    );
  }
  return (
    <div
      className={className}
      role="img"
      aria-label={alt || undefined}
      style={{ background: color.background, color: color.stroke, ...style }}
      dangerouslySetInnerHTML={{ __html: CATEGORY_ICONS[category] || CATEGORY_ICONS.other }}
    />
  );
}
