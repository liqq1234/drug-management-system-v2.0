package com.drug.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drug.dto.CustomerOrderRequest;
import com.drug.dto.ShopDrugVO;
import com.drug.entity.*;
import com.drug.mapper.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "用户端-药品商城")
@RestController
@RequestMapping("/api/shop")
public class ShopController {

    @Autowired
    private DrugMapper drugMapper;
    @Autowired
    private DrugTypeMapper drugTypeMapper;
    @Autowired
    private DrugBatchMapper batchMapper;
    @Autowired
    private InventoryMapper inventoryMapper;
    @Autowired
    private CustomerOrderMapper orderMapper;
    @Autowired
    private CustomerOrderItemMapper orderItemMapper;
    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "获取药品分类列表")
    @GetMapping("/types")
    public List<DrugType> getTypes() {
        return drugTypeMapper.selectList(new LambdaQueryWrapper<DrugType>().orderByAsc(DrugType::getSortOrder));
    }

    @Operation(summary = "获取药品列表（支持分类筛选和搜索）")
    @GetMapping("/drugs")
    public List<ShopDrugVO> getDrugs(
            @RequestParam(required = false) Integer typeId,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Drug> wrapper = new LambdaQueryWrapper<Drug>().eq(Drug::getStatus, 1);
        if (typeId != null) wrapper.eq(Drug::getTypeId, typeId);
        if (keyword != null && !keyword.isEmpty()) wrapper.like(Drug::getName, keyword);
        List<Drug> drugs = drugMapper.selectList(wrapper);

        Map<Integer, String> typeMap = drugTypeMapper.selectList(null).stream()
                .collect(Collectors.toMap(DrugType::getId, DrugType::getName, (a, b) -> a));

        List<ShopDrugVO> result = new ArrayList<>();
        for (Drug drug : drugs) {
            ShopDrugVO vo = new ShopDrugVO();
            vo.setId(drug.getId());
            vo.setName(drug.getName());
            vo.setCode(drug.getCode());
            vo.setTypeId(drug.getTypeId());
            vo.setTypeName(typeMap.getOrDefault(drug.getTypeId(), "其他"));
            vo.setUnit(drug.getUnit());
            vo.setSpecification(drug.getSpecification());
            vo.setDescription(drug.getDescription());

            List<DrugBatch> batches = batchMapper.selectList(
                    new LambdaQueryWrapper<DrugBatch>().eq(DrugBatch::getDrugId, drug.getId()));
            BigDecimal minPrice = batches.stream()
                    .map(DrugBatch::getRetailPrice)
                    .min(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
            vo.setPrice(minPrice);

            int totalStock = 0;
            for (DrugBatch b : batches) {
                List<Inventory> invList = inventoryMapper.selectList(
                        new LambdaQueryWrapper<Inventory>()
                                .eq(Inventory::getBatchId, b.getId())
                                .eq(Inventory::getLocationId, 2));
                totalStock += invList.stream().mapToInt(Inventory::getStockNum).sum();
            }
            vo.setTotalStock(totalStock);
            result.add(vo);
        }
        return result;
    }

    @Operation(summary = "获取药品详情")
    @GetMapping("/drugs/{id}")
    public ShopDrugVO getDrugDetail(@PathVariable Integer id) {
        Drug drug = drugMapper.selectById(id);
        if (drug == null) throw new RuntimeException("药品不存在");

        ShopDrugVO vo = new ShopDrugVO();
        vo.setId(drug.getId());
        vo.setName(drug.getName());
        vo.setCode(drug.getCode());
        vo.setTypeId(drug.getTypeId());
        vo.setUnit(drug.getUnit());
        vo.setSpecification(drug.getSpecification());
        vo.setDescription(drug.getDescription());

        DrugType type = drugTypeMapper.selectById(drug.getTypeId());
        vo.setTypeName(type != null ? type.getName() : "其他");

        List<DrugBatch> batches = batchMapper.selectList(
                new LambdaQueryWrapper<DrugBatch>().eq(DrugBatch::getDrugId, id));
        BigDecimal minPrice = batches.stream()
                .map(DrugBatch::getRetailPrice)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        vo.setPrice(minPrice);

        int totalStock = 0;
        for (DrugBatch b : batches) {
            List<Inventory> invList = inventoryMapper.selectList(
                    new LambdaQueryWrapper<Inventory>()
                            .eq(Inventory::getBatchId, b.getId())
                            .eq(Inventory::getLocationId, 2));
            totalStock += invList.stream().mapToInt(Inventory::getStockNum).sum();
        }
        vo.setTotalStock(totalStock);
        return vo;
    }

    @Operation(summary = "提交订单")
    @PostMapping("/order")
    public Map<String, Object> submitOrder(@RequestBody CustomerOrderRequest request, Authentication auth) {
        String username = auth.getName();
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) throw new RuntimeException("用户不存在");

        CustomerOrder order = new CustomerOrder();
        order.setOrderNo("CO" + System.currentTimeMillis());
        order.setUserId(user.getId());
        order.setAddress(request.getAddress());
        order.setPhone(request.getPhone());
        order.setRemark(request.getRemark());
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<CustomerOrderItem> items = new ArrayList<>();

        for (CustomerOrderRequest.OrderItemDTO dto : request.getItems()) {
            Drug drug = drugMapper.selectById(dto.getDrugId());
            if (drug == null) throw new RuntimeException("药品不存在: " + dto.getDrugId());

            List<DrugBatch> batches = batchMapper.selectList(
                    new LambdaQueryWrapper<DrugBatch>().eq(DrugBatch::getDrugId, dto.getDrugId()));
            BigDecimal price = batches.stream()
                    .map(DrugBatch::getRetailPrice)
                    .min(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);

            CustomerOrderItem item = new CustomerOrderItem();
            item.setDrugId(drug.getId());
            item.setDrugName(drug.getName());
            item.setSpecification(drug.getSpecification());
            item.setPrice(price);
            item.setNum(dto.getNum());
            items.add(item);

            totalAmount = totalAmount.add(price.multiply(new BigDecimal(dto.getNum())));
        }

        order.setTotalAmount(totalAmount);
        orderMapper.insert(order);

        for (CustomerOrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        return Map.of("message", "下单成功", "orderNo", order.getOrderNo(), "totalAmount", totalAmount);
    }

    @Operation(summary = "查询我的订单列表")
    @GetMapping("/orders")
    public List<CustomerOrder> myOrders(Authentication auth) {
        String username = auth.getName();
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) return List.of();
        return orderMapper.selectList(new LambdaQueryWrapper<CustomerOrder>()
                .eq(CustomerOrder::getUserId, user.getId())
                .orderByDesc(CustomerOrder::getCreateTime));
    }

    @Operation(summary = "查询订单详情")
    @GetMapping("/orders/{id}")
    public Map<String, Object> orderDetail(@PathVariable Integer id, Authentication auth) {
        String username = auth.getName();
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        CustomerOrder order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new RuntimeException("订单不存在");
        }
        List<CustomerOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<CustomerOrderItem>().eq(CustomerOrderItem::getOrderId, id));
        return Map.of("order", order, "items", items);
    }
}
