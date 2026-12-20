import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import BidForm from './BidForm';

const auction = { currentPrice: 450000, minIncrement: 20000 };

describe('BidForm', () => {
  it('starts with the minimum bid (current price + increment)', () => {
    render(<BidForm auction={auction} onBid={() => {}} />);
    expect(screen.getByLabelText(/tu oferta/i)).toHaveValue(470000);
  });

  it('rejects a bid below the minimum and does not send it', () => {
    const onBid = vi.fn();
    render(<BidForm auction={auction} onBid={onBid} />);
    fireEvent.change(screen.getByLabelText(/tu oferta/i), { target: { value: '460000' } });
    fireEvent.click(screen.getByRole('button', { name: /pujar/i }));
    expect(onBid).not.toHaveBeenCalled();
    expect(screen.getByText(/al menos/i)).toBeInTheDocument();
  });

  it('sends a valid bid', () => {
    const onBid = vi.fn();
    render(<BidForm auction={auction} onBid={onBid} />);
    fireEvent.change(screen.getByLabelText(/tu oferta/i), { target: { value: '500000' } });
    fireEvent.click(screen.getByRole('button', { name: /pujar/i }));
    expect(onBid).toHaveBeenCalledWith(500000);
  });
});
