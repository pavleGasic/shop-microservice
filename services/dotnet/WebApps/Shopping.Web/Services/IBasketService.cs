using Refit;
using Shopping.Web.Models.Basket;
using System.Net;

namespace Shopping.Web.Services
{
    public interface IBasketService
    {
        [Get("/basket/basket/{userName}")]
        Task<BasketModel> GetBasket(string userName);

        [Post("/basket/basket")]
        Task<BasketModel> StoreBasket(BasketModel request);

        [Delete("/basket/basket/{userName}")]
        Task<SuccessOperationModel> DeleteBasket(string userName);

        [Post("/basket/basket/checkout")]
        Task<SuccessOperationModel> CheckoutBasket(BasketCheckoutModel request);

        public async Task<BasketModel> LoadUserBasket()
        {
            var userName = "john";
            BasketModel basket;

            try
            {
                basket = await GetBasket(userName);
            }
            catch (ApiException apiException) when (apiException.StatusCode == HttpStatusCode.NotFound || apiException.StatusCode == HttpStatusCode.BadRequest)
            {
                basket = new BasketModel
                {
                    userName = userName,
                    items = []
                };
            }

            return basket;
        }
    }
}
