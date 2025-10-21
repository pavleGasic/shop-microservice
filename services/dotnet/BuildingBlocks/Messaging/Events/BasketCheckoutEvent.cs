namespace Messaging.Events
{
    public record BasketCheckoutEvent : IntegrationEvent
    {
        public string UserName { get; set; } = default!;
        public Guid CustomerId{ get; set; } = default!;
        public double TotalPrice { get; set; } = default!;
        public string FirstName { get; set; } = default!;
        public string LastName { get; set; } = default!;
        public string EmailAddress { get; set; } = default!;
        public string AddressLine { get; set; } = default!;
        public string Country { get; set; } = default!;
        public string State { get; set; } = default!;
        public string ZipCode { get; set; } = default!;
        public string CardName { get; set; } = default!;
        public string CardNumber { get; set; } = default!;
        public string Expiration { get; set; } = default!;
        public string CVC { get; set; } = default!;
        public int PaymentMethod { get; set; } = default!;

        public List<BasketCheckoutItem> OrderItems { get; set; } = new();
    }

    public record BasketCheckoutItem
    {
        public Guid ProductId { get; set; }
        public string ProductName { get; set; } = default!;
        public double Price { get; set; }
        public int Quantity { get; set; }
    }
}
