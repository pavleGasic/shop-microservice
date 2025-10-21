using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using Shopping.Web.Models.Basket;
using Shopping.Web.Services;

namespace Shopping.Web.Pages
{
    public class CartModel(IBasketService basketService) : PageModel
    {
        public BasketModel Cart { get; set; } = new BasketModel();
        public async Task<IActionResult> OnGetAsync()
        {
            Cart = await basketService.LoadUserBasket();

            return Page();
        }

        public async Task<IActionResult> OnPostRemoveToCartAsync(Guid productId)
        {
            Cart = await basketService.LoadUserBasket();

            Cart.items.RemoveAll(x => x.productId == productId);

            await basketService.StoreBasket(Cart);

            return RedirectToPage();
        }
    }
}
