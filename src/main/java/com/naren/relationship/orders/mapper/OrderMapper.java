package com.naren.relationship.orders.mapper;

import com.naren.relationship.orders.proto.CreateOrderRequest;
import com.naren.relationship.orders.proto.CreateOrderResponse;
import com.naren.relationship.orders.proto.Order;
import com.naren.relationship.orders.proto.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE) // tells MapStruct to use protobuf builders)
public abstract class OrderMapper {

    // ===== OrderItem =====
    @Mapping(target = "productName", source = "product")
    public abstract OrderItem toProtoItem(com.naren.relationship.orders.entity.OrderItem orderItem);

    @Mapping(target = "product", source = "productName")
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract com.naren.relationship.orders.entity.OrderItem toEntityItem(OrderItem proto);

    // ===== Order =====
    @Mapping(target = "orderItemsList", ignore = true) // handle manually
    protected abstract Order mapOrderFields(com.naren.relationship.orders.entity.Order source);

    public Order toProto(com.naren.relationship.orders.entity.Order entity) {
        Order.Builder builder = mapOrderFields(entity).toBuilder();
        if (entity.getOrderItems() != null) {
            builder.clearOrderItems(); // clear first
            builder.addAllOrderItems(
                    entity.getOrderItems().stream()
                            .map(this::toProtoItem)
                            .toList()
            );
        }
        return builder.build();
    }

    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "id", ignore = true)
    protected abstract com.naren.relationship.orders.entity.Order mapOrderEntityFields(Order proto);

    public com.naren.relationship.orders.entity.Order toEntity(Order proto) {
        com.naren.relationship.orders.entity.Order entity = mapOrderEntityFields(proto);
        entity.setOrderItems(
                proto.getOrderItemsList().stream()
                        .map(this::toEntityItem)
                        .toList()
        );
        return entity;
    }

    //createOrderRequest -> Entity
    @Mapping(target = "order.id", ignore = true)
    protected abstract CreateOrderRequest toCreateRequestProto(Order order);

    // ========= CreateOrderResponse =========
    public CreateOrderResponse toCreateOrderResponse(com.naren.relationship.orders.entity.Order entity) {
        return CreateOrderResponse.newBuilder()
                .setOrder(toProto(entity))
                .build();
    }

    //toProtoList
    public List<Order> toProtoList(List<com.naren.relationship.orders.entity.Order> orders) {
        return orders.stream()
                .map(this::toProto)
                .toList();
    }

}
