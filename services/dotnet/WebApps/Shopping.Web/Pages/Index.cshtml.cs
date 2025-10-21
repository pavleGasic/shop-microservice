using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using Shopping.Web.Models.Basket;
using Shopping.Web.Models.Catalog;
using Shopping.Web.Services;

namespace Shopping.Web.Pages
{
    public class IndexModel(ICatalogService _catalogService, IBasketService _basketService, ILogger<IndexModel> _logger) : PageModel
    {
        public IEnumerable<ProductModel> ProductList { get; set; } = new List<ProductModel>();


        public async Task<IActionResult> OnGetAsync()
        {
            _logger.LogInformation("Index page visited");
            var result = await _catalogService.GetProducts();
            ProductList = result.Products;
            return Page();
        }

        public async Task<IActionResult> OnPostAddToCartAsync(Guid productId)
        {
            var product = await _catalogService.GetProduct(productId);

            var basket = await _basketService.LoadUserBasket();

            basket.items.Add(new BasketItemModel
            {
                productId = productId,
                productName = product.Product.Name,
                price = product.Product.Price,
                quantity = 1,
                color = "black"
            });

            await _basketService.StoreBasket(basket);

            return RedirectToPage("Cart");
        }

    }
}
