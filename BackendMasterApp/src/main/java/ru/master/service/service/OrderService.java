package ru.master.service.service;

import org.springframework.data.domain.Page;
import ru.master.service.admin.model.dto.responce.AdminOrderSummaryResDto;
import ru.master.service.model.dto.OrderFilterDto;
import ru.master.service.model.dto.request.*;
import ru.master.service.model.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    IdDto create(CreateOrderReqDto reqDto);

    OrderDetailForClientResDto getByIdForClient(UUID orderId);

    List<AllClientOrderResDto> getAllClientOrders();

    void cancelOrderForClient(UUID orderId, CancelOrderForClientDto reqDto);

    void completeOrderForClient(UUID orderId, CompleteOrderForClientDto reqDto);

    List<MasterAvailableOrdersResDto> getMasterAvailableOrders();

    List<MasterCompletedOrdersResDto> getMasterCompletedOrders();

    List<MasterActiveOrdersResDto> getMasterActiveOrders();

    OrderDetailForMasterResDto getByIdForMaster(UUID orderId);

    OrderDetailForAdminResDto getByIdForAdmin(UUID orderId);

    void arriveOrderForMaster(UUID orderId);

    void acceptOrderForMaster(UUID orderId);

    void availabilityOrderForMaster();

    void postponeOrderForMaster(UUID orderId, PostponeReqForMasterDto reqDto);

    void updateOrderPrice(UUID orderId, UpdateOrderPriceReqDto reqDto);

    AdminOrderSummaryResDto getAdminOrderSummary();

    PaymentResDto createPaymentForOrder(UUID orderId, PayMethodReqDto payMethodDto);

    void choosePaymentMethod(UUID orderId, ChoosePaymentMethodReqDto dto);

    Page<OrdersForAdminResDto> getAllOrdersForAdmin(OrderFilterDto criteria);
}
