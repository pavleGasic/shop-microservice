namespace Ordering.Application.Orders.Queries.GetOrders
{
    public class GetOrdersHandler
        (IApplicationDbContext dbContext)
        : IQueryHandler<GetOrdersQuery, GetOrdersResult>
    {
        public async Task<GetOrdersResult> Handle(GetOrdersQuery query, CancellationToken cancellationToken)
        {
            var pageIndex = query.PaginationRequest.PageIndex;
            var pageSize = query.PaginationRequest.PageSize;

            var totalCount = await dbContext.Orders.LongCountAsync(cancellationToken);

            var ordersPage = await dbContext.Orders
                .AsNoTracking()
                .OrderBy(o => o.OrderName.Value)
                .Skip(pageSize * pageIndex)
                .Take(pageSize)
                .ToListAsync(cancellationToken);

            var orderIds = ordersPage.Select(o => o.Id).ToList();

            var orderItems = await dbContext.OrderItems
                .Where(oi => orderIds.Contains(oi.OrderId))
                .ToListAsync(cancellationToken);

            foreach (var order in ordersPage)
            {
                var items = orderItems.Where(oi => oi.OrderId.Value == order.Id.Value).ToList();

                order.AddOrderItems(items);
            }

            return new GetOrdersResult(new PaginatedResult<OrderDto>(
                pageIndex, pageSize, totalCount, ordersPage.ToOrderDtoList()));
        }
    }
}
