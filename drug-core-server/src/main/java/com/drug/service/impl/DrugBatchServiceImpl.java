package com.drug.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drug.entity.DrugBatch;
import com.drug.mapper.DrugBatchMapper;
import com.drug.service.DrugBatchService;
import org.springframework.stereotype.Service;

@Service
public class DrugBatchServiceImpl extends ServiceImpl<DrugBatchMapper, DrugBatch> implements DrugBatchService {
}
