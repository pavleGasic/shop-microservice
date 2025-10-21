namespace Shopping.Web.Models.Basket
{
    public class BasketModel
    {
        public string userName { get; set; } = default!;
        public List<BasketItemModel> items { get; set; } = new();
        public double TotalPrice => items.Sum(x => x.price * x.quantity);
    }

    public class BasketItemModel
    {
        public int quantity { get; set; } = default!;
        public string color { get; set; } = default!;
        public double price { get; set; } = default!;
        public Guid productId { get; set; } = default!;
        public string productName { get; set; } = default!;
    }

    public record SuccessOperationModel(bool isSuccess);
}
