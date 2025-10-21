using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using Shopping.Web.Models.Basket;
using Shopping.Web.Models.Catalog;
using Shopping.Web.Services;

namespace Shopping.Web.Pages
{
    public class ProductListModel(ICatalogService _catalogService, IBasketService _basketService) : PageModel
    {
        public IEnumerable<string> CategoryList { get; set; } = [];
        public IEnumerable<ProductModel> ProductList { get; set; } = [];

        [BindProperty(SupportsGet = true)]
        public string SelectedCategory { get; set; } = default!;

        [BindProperty(SupportsGet = true)]
        public int PageNumber { get; set; } = 1;

        public int PageSize { get; set; } = 6;
        public int TotalPages { get; set; }

        public async Task<IActionResult> OnGetAsync(string categoryName, int? pageNumber) 
        {
            PageNumber = pageNumber ?? 1;

            var response = await _catalogService.GetProducts(PageNumber, PageSize);

            CategoryList = response.Products.SelectMany(p => p.Categories).Distinct();

            if(!string.IsNullOrWhiteSpace(categoryName)) 
            {
                ProductList = response.Products.Where(p => p.Categories.Contains(categoryName));
                SelectedCategory = categoryName;
            }
            else
            {
                ProductList = response.Products;
            }

            TotalPages = 2;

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
