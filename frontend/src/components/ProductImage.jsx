import { CATEGORY_COLORS, CATEGORY_ICONS } from '../data/categories';

/** Product illustration based on its category */
export default function ProductImage({ category, className = 'auction-card__image', style = {} }) {
  const color = CATEGORY_COLORS[category] || CATEGORY_COLORS.other;
  return (
    <div
      className={className}
      style={{ background: color.background, color: color.stroke, ...style }}
      dangerouslySetInnerHTML={{ __html: CATEGORY_ICONS[category] || CATEGORY_ICONS.other }}
    />
  );
}
