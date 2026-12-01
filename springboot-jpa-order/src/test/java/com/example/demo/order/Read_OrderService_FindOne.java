package com.example.demo.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.demo.service.OrderService;

@SpringBootTest
public class Read_OrderService_FindOne {
	
	@Autowired
	private OrderService orderService;
	
	@Test
	public void findOne() {
		
		System.out.println(orderService.findById(1));
		
	}
	
}
