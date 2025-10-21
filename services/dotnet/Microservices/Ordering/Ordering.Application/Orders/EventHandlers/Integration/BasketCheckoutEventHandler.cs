using MassTransit;
using Messaging.Events;
using Ordering.Application.Dtos;
using Ordering.Application.Orders.Commands.CreateOrder;

namespace Ordering.Application.Orders.EventHandlers.Integration
{
    public class BasketCheckoutEventHandler
        (ISender sender, ILogger<BasketCheckoutEventHandler> logger)
        : IConsumer<BasketCheckoutEvent>
    {
        public async Task Consume(ConsumeContext<BasketCheckoutEvent> context)
        {
            logger.LogInformation("Event Handled: {Event}", context.Message.GetType().Name);

            var command = MapCreateNewOrderCommand(context.Message);
            await sender.Send(command);
        }

        private CreateOrderCommand MapCreateNewOrderCommand(BasketCheckoutEvent basketCheckoutEvent)
        {
            var address = new AddressDto(
                basketCheckoutEvent.FirstName,
                basketCheckoutEvent.LastName,
                basketCheckoutEvent.EmailAddress,
                basketCheckoutEvent.AddressLine,
                basketCheckoutEvent.Country,
                basketCheckoutEvent.State,
                basketCheckoutEvent.ZipCode);

            var payment = new PaymentDto(
                    basketCheckoutEvent.CardName,
                    basketCheckoutEvent.CardNumber,
                    basketCheckoutEvent.Expiration,
                    basketCheckoutEvent.CVC,
                    basketCheckoutEvent.PaymentMethod);

            var orderId = Guid.NewGuid();

            var newOrder = new OrderDto(
                Id: orderId,
                CustomerId: basketCheckoutEvent.CustomerId,
                OrderName: "ORD_" + orderId.ToString(),
                ShippingAddress: address,
                BillingAddress: address,
                Payment: payment,
                Status: Ordering.Domain.Enums.OrderStatus.Pending,
                OrderItems: basketCheckoutEvent.OrderItems.Select(e => new OrderItemDto(
                    OrderId: orderId,
                    ProductId: e.ProductId,
                    Quantity: e.Quantity,
                    Price: Convert.ToDecimal(e.Price))).ToList());


            return new CreateOrderCommand(newOrder);
        }
    }
}
