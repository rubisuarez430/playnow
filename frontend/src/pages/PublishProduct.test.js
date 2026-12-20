import { describe, expect, it } from 'vitest';
import { validateImage } from './PublishProduct';

describe('product photo validation', () => {
  it('accepts JPG, PNG and WEBP up to 2 MB', () => {
    expect(validateImage({ type: 'image/png', size: 1024 })).toBe('');
    expect(validateImage(null)).toBe('');
  });

  it('rejects other types and files over 2 MB', () => {
    expect(validateImage({ type: 'application/pdf', size: 1024 })).toMatch(/JPG, PNG o WEBP/);
    expect(validateImage({ type: 'image/jpeg', size: 3 * 1024 * 1024 })).toMatch(/2 MB/);
  });
});
