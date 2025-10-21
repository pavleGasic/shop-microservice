# See https://aka.ms/customizecontainer to learn how to customize your debug container and how Visual Studio uses this Dockerfile to build your images for faster debugging.

# This stage is used when running from VS in fast mode (Default for Debug configuration)
FROM mcr.microsoft.com/dotnet/aspnet:8.0 AS base
USER $APP_UID
WORKDIR /app
EXPOSE 8080
EXPOSE 8081


# This stage is used to build the service project
FROM mcr.microsoft.com/dotnet/sdk:8.0 AS build
ARG BUILD_CONFIGURATION=Release
WORKDIR /src
COPY ["Microservices/Ordering/OrderingMicroservice/OrderingMicroservice.csproj", "Microservices/Ordering/OrderingMicroservice/"]
COPY ["Microservices/Ordering/Ordering.Application/Ordering.Application.csproj", "Microservices/Ordering/Ordering.Application/"]
COPY ["BuildingBlocks/BuildingBlocks/BuildingBlocks.csproj", "BuildingBlocks/BuildingBlocks/"]
COPY ["BuildingBlocks/Messaging/Messaging.csproj", "BuildingBlocks/Messaging/"]
COPY ["Microservices/Ordering/Ordering.Domain/Ordering.Domain.csproj", "Microservices/Ordering/Ordering.Domain/"]
COPY ["Microservices/Ordering/Ordering.Infrastructure/Ordering.Infrastructure.csproj", "Microservices/Ordering/Ordering.Infrastructure/"]
RUN dotnet restore "./Microservices/Ordering/OrderingMicroservice/OrderingMicroservice.csproj"
COPY . .
WORKDIR "/src/Microservices/Ordering/OrderingMicroservice"
RUN dotnet build "./OrderingMicroservice.csproj" -c $BUILD_CONFIGURATION -o /app/build

# This stage is used to publish the service project to be copied to the final stage
FROM build AS publish
ARG BUILD_CONFIGURATION=Release
RUN dotnet publish "./OrderingMicroservice.csproj" -c $BUILD_CONFIGURATION -o /app/publish /p:UseAppHost=false

# This stage is used in production or when running from VS in regular mode (Default when not using the Debug configuration)
FROM base AS final
WORKDIR /app
COPY --from=publish /app/publish .
ENTRYPOINT ["dotnet", "OrderingMicroservice.dll"]