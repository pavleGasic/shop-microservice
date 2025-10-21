namespace Ordering.Domain.ValueObject
{
    public record Payment
    {
        public string? CardName { get; } = default!;
        public string CardNumber { get; } = default!;
        public string Expiration { get; } = default!;
        public string CVC { get; } = default!;
        public int PaymentMethod { get; } = default!;

        protected Payment()
        {
        }

        private Payment(string cardName, string cardNumber, string expiration, string cvc, int paymentMethod)
        {
            CardName = cardName;
            CardNumber = cardNumber;
            Expiration = expiration;
            CVC = cvc;
            PaymentMethod = paymentMethod;
        }

        public static Payment Of(string cardName, string cardNumber, string expiration, string cvc, int paymentMethod)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(cardNumber);
            ArgumentException.ThrowIfNullOrWhiteSpace(cardName);
            ArgumentException.ThrowIfNullOrWhiteSpace(cvc);
            ArgumentOutOfRangeException.ThrowIfGreaterThan(cvc.Length, 3);

            return new Payment(cardName, cardNumber, expiration, cvc, paymentMethod);
        }
    }
}
