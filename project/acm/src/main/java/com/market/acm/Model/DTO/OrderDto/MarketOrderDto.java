package com.market.acm.Model.DTO.OrderDto;

public class MarketOrderDto {
    private int orderId;

   private int MarketId;

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getMarketId() {
        return MarketId;
    }

    public void setMarketId(int marketId) {
        MarketId = marketId;
    }
}
