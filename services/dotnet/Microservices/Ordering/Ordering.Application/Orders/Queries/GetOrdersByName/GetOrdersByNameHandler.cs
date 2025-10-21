namespace Ordering.Application.Orders.Queries.GetOrdersByName
{
    public class GetOrdersByNameHandler
        (IApplicationDbContext dbContext)
        : IQueryHandler<GetOrdersByNameQuery, GetOrdersByNameResult>
    {
        public async Task<GetOrdersByNameResult> Handle(GetOrdersByNameQuery query, CancellationToken cancellationToken)
        {
            var orders = await dbContext.Orders
                .AsNoTracking()
                .Where(o => o.OrderName.Value.Contains(query.Name))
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

            return new GetOrdersByNameResult(orders.ToOrderDtoList());
        }       
    }
}
