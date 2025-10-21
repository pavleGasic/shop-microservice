using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using Shopping.Web.Models.Basket;
using Shopping.Web.Models.Catalog;
using Shopping.Web.Services;

namespace Shopping.Web.Pages
{
    public class ProductDetailModel(ICatalogService _catalogService, IBasketService _basketService) : PageModel
    {
        public ProductModel Product { get; set; } = default!;

        [BindProperty]
        public string Color { get; set; } = default!;

        [BindProperty]
        public int Quantity { get; set; } = default!;

        public async Task<IActionResult> OnGetAsync(Guid productId)
        {
            var response = await _catalogService.GetProduct(productId);
            Product = response.Product;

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
                color = "Red"
            });

            await _basketService.StoreBasket(basket);

            return RedirectToPage("Cart");
        }
    }
}
