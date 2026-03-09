package com.drug.service;

import com.drug.entity.CustomerOrder;
import java.util.List;
import java.util.Map;

public interface CustomerOrderService {
    List<CustomerOrder> listAll();
    Map<String, Object> getOrderDetail(Integer id);
    void confirmOrder(Integer id);
    void completeOrder(Integer id);
    void cancelOrder(Integer id);
}
