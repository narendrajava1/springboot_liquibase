package com.naren.relationship.orders.grpc;

import com.naren.relationship.orders.entity.Order;
import com.naren.relationship.orders.mapper.OrderMapper;
import com.naren.relationship.orders.proto.*;
import com.naren.relationship.orders.service.OrderService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;

@GrpcService
@RequiredArgsConstructor
public class OrderGrpcService extends OrderServiceGrpc.OrderServiceImplBase {

    private final OrderService orderService;
    // Using MapStruct for object mapping
    private final OrderMapper orderMapper;

    // ---------- CREATE ----------
    @Override
    public void createOrder(CreateOrderRequest request, StreamObserver<CreateOrderResponse> responseObserver) {
        Order entity = orderMapper.toEntity(request.getOrder());
        Order saved = orderService.saveOrder(entity);
        responseObserver.onNext(orderMapper.toCreateOrderResponse(saved));
        responseObserver.onCompleted();
    }

    // ---------- GET ----------
    @Override
    public void getOrder(GetOrderRequest request, StreamObserver<GetOrderResponse> responseObserver) {
        Order found = orderService.getOrderById(request.getId()).orElse(null);

        GetOrderResponse response = GetOrderResponse.newBuilder()
                .setOrder(orderMapper.toProto(found))
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // ---------- UPDATE ----------
    @Override
    public void updateOrder(UpdateOrderRequest request, StreamObserver<UpdateOrderResponse> responseObserver) {
        Order entity = orderMapper.toEntity(request.getOrder());
        Order updated = orderService.updateOrder(entity);

        UpdateOrderResponse response = UpdateOrderResponse.newBuilder()
                .setOrder(orderMapper.toProto(updated))
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // ---------- DELETE ----------
    @Override
    public void deleteOrder(DeleteOrderRequest request, StreamObserver<DeleteOrderResponse> responseObserver) {
        boolean success = orderService.deleteOrderById(request.getId());

        DeleteOrderResponse response = DeleteOrderResponse.newBuilder()
                .setSuccess(success)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // ---------- LIST ----------
    @Override
    public void listOrders(ListOrdersRequest request, StreamObserver<ListOrdersResponse> responseObserver) {
        List<Order> all = orderService.getAllOrders();

        ListOrdersResponse response = ListOrdersResponse.newBuilder()
                .addAllOrders(orderMapper.toProtoList(all))
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // ---------- HELPERS ----------
    // with out mapstruct
    /*private Order protoToEntity(com.naren.relationship.orders.proto.Order proto) {
        Order entity = new Order();
        if (proto.hasId()) {
            entity.setId(proto.getId().getValue());
        }
        entity.setCustomerName(proto.getCustomerName());

        List<OrderItem> items = proto.getOrderItemsList().stream().map(pi -> {
            OrderItem item = new OrderItem();
            if (pi.hasId()) {
                item.setId(pi.getId().getValue());
            }
            item.setProduct(pi.getProductName());
            item.setQuantity(pi.getQuantity());
            return item;
        }).collect(Collectors.toList());

        entity.setOrderItems(items);
        return entity;
    }

    private com.naren.relationship.orders.proto.Order entityToProto(Order entity) {
        com.naren.relationship.orders.proto.Order.Builder builder =
                com.naren.relationship.orders.proto.Order.newBuilder()
                        .setId(Int64Value.of(entity.getId()))
                        .setCustomerName(entity.getCustomerName());

        if (entity.getOrderItems() != null) {
            builder.addAllOrderItems(
                    entity.getOrderItems().stream()
                            .map(item -> com.naren.relationship.orders.proto.OrderItem.newBuilder()
                                    .setId(Int64Value.of(item.getId()))
                                    .setProductName(item.getProduct())
                                    .setQuantity(item.getQuantity())
                                    .build())
                            .collect(Collectors.toList())
            );
        }

        return builder.build();
    }*/
}
