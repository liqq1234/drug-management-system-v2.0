package com.drug.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drug.entity.CustomerOrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerOrderItemMapper extends BaseMapper<CustomerOrderItem> {
}
