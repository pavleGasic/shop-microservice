namespace Ordering.Application.Orders.Queries.GetOrdersByCustomer
{
    public class GetOrdersByCustomerHandler
        (IApplicationDbContext dbContext)
        : IQueryHandler<GetOrdersByCustomerQuery, GetOrdersByCustomerResult>
    {
        public async Task<GetOrdersByCustomerResult> Handle(GetOrdersByCustomerQuery query, CancellationToken cancellationToken)
        {
            var orders = await dbContext.Orders
                .AsNoTracking()
                .Where(o => o.CustomerId == CustomerId.Of(query.CustomerId))
                .OrderBy(o => o.OrderName.Value)
                .ToListAsync(cancellationToken);

            var orderIds = orders.Select(o => o.Id).ToList();

            var orderItems = await dbContext.OrderItems
                .Where(oi => orderIds.Contains(oi.OrderId))
                .ToListAsync(cancellationToken);

            foreach (var order in orders)
            {
                var items = orderItems.Where(oi => oi.OrderId.Value == order.Id.Value).ToList();

                order.AddOrderItems(items);
            }

            return new GetOrdersByCustomerResult(orders.ToOrderDtoList());
        }
    }
}
