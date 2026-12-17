package com.example.demo.order;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.demo.model.Order;
import com.example.demo.repository.OrderRepository;

@SpringBootTest
public class Read_OrderByUsername {
	
	@Autowired
	private OrderRepository orderRepository;
	
	@Test
	public void find() {
		
		List<Order> orders = orderRepository.findAllByUsernameWithItems("bob");
		
		orders.forEach(System.out::println);
		
	}
	
}
