package com.example.demo.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.CheckoutForm;
import com.example.demo.dto.OrderDto;
import com.example.demo.dto.OrderItemForm;
import com.example.demo.dto.QuantityForm;
import com.example.demo.service.OrderService;

/**
操作	                HTTP	網址
==================================================================
新增訂單     	        POST	/api/orders
查詢所有訂單	        GET	    /api/orders
查詢一張訂單	        GET	    /api/orders/{orderId}
加入明細	            POST	/api/orders/{orderId}/items
修改明細數量	        PATCH	/api/orders/{orderId}/items/{itemId}/update
刪除明細	            DELETE	/api/orders/{orderId}/items/{itemId}/delete
取消訂單               PATCH   /api/orders/{orderId}/cancel
結帳、開立發票	        POST	/api/orders/{orderId}/checkout
指派人員	            POST	/api/orders/{orderId}/staffs
解除指派	            DELETE	/api/orders/{orderId}/staffs/{staffId}
==================================================================
*/

@RestController
@RequestMapping("/api/orders")
public class RestOrderController {
	
	@Autowired
	private OrderService orderService;
	
	// 1.新增訂單 POST /api/orders
	@PostMapping
	public ResponseEntity<ApiResponse<Integer>> createOrder(Principal principal) {
		// Principal 裡面含有登入資訊
		String username = principal.getName();
		
		Integer orderId = orderService.createEmpty(username);
		return ResponseEntity.ok(ApiResponse.success("新增訂單成功", orderId));
	}
	
	// 2.查詢所有訂單 GET /api/orders
	@GetMapping
	public ResponseEntity<ApiResponse<List<OrderDto>>> findAll() {
		List<OrderDto> orders = orderService.findAll();
		return ResponseEntity.ok(ApiResponse.success("查詢多筆成功", orders));
	}
	
	// 3.查詢一張訂單 GET /api/orders/{orderId}
	@GetMapping("/{orderId}")
	public ResponseEntity<ApiResponse<OrderDto>> findById(@PathVariable Integer orderId) {
		OrderDto order = orderService.findById(orderId);
		return ResponseEntity.ok(ApiResponse.success("查詢單筆成功", order));
	}
	
	// 4.加入明細 POST /api/orders/{orderId}/items
	@PostMapping("/{orderId}/items")
	public ResponseEntity<ApiResponse<OrderItemForm>> addItem(@PathVariable Integer orderId, @RequestBody OrderItemForm form) {
		
		orderService.addItem(orderId, form);
		
		return ResponseEntity.ok(ApiResponse.success("加入訂單明細成功", form));
	}
	
	// 5.修改明細數量 PATCH /api/orders/{orderId}/items/{itemId}/update
	@PatchMapping("/{orderId}/items/{itemId}/update")
	public ResponseEntity<ApiResponse<QuantityForm>> updateItemQuantity(
			@PathVariable Integer orderId, @PathVariable Integer itemId, @RequestBody QuantityForm form) {
		
		orderService.updateQuantity(orderId, itemId, form.getQuantity());
		
		return ResponseEntity.ok(ApiResponse.success("加入訂單明細項目的數量修改成功", form));
	}
	
	// 6.刪除明細 DELETE /api/orders/{orderId}/items/{itemId}/delete
	@DeleteMapping("/{orderId}/items/{itemId}/delete")
	public ResponseEntity<ApiResponse<Void>> removeItem(@PathVariable Integer orderId, @PathVariable Integer itemId) {
		orderService.removeItem(orderId, itemId);
		return ResponseEntity.ok(ApiResponse.success("刪除訂單:{%d} 明細項目:{%d} 成功".formatted(orderId, itemId), null));
	}
	
	// 7.取消訂單 PATCH /api/orders/{orderId}/cancel
	@PatchMapping("/{orderId}/cancel")
	public ResponseEntity<ApiResponse<Void>> cencelOrder(@PathVariable Integer orderId) {
		// 取消訂單
		orderService.cancelOrder(orderId);
		return ResponseEntity.ok(ApiResponse.success("取消訂單:{%d} 成功".formatted(orderId), null));
	} 
	
	// 8.結帳、開立發票 POST /api/orders/{orderId}/checkout
	@PostMapping("/{orderId}/checkout")
	public ResponseEntity<ApiResponse<Void>> checkout(@PathVariable Integer orderId, @RequestBody CheckoutForm form) {
		// 結帳、開立發票
		orderService.checkout(orderId, form);
		return ResponseEntity.ok(ApiResponse.success("結帳訂單:{%d} 成功".formatted(orderId), null));
	}
	
	// 9.指派人員 POST /api/orders/{orderId}/staffs
	// 範例: /api/orders/9/staffs?staffId=98001
	@PostMapping("/{orderId}/staffs")
	public ResponseEntity<ApiResponse<Void>> addStaff(@PathVariable Integer orderId, @RequestParam Integer staffId) {
		orderService.addStaff(orderId, staffId);
		return ResponseEntity.ok(ApiResponse.success("訂單:{%d} 指派人員:{%d}成功".formatted(orderId, staffId), null));
	}
	
	// 10.解除指派 DELETE /api/orders/{orderId}/staffs/{staffId}
	// 範例: /api/orders/9/staffs/98001
	@DeleteMapping("/{orderId}/staffs/{staffId}")
	public ResponseEntity<ApiResponse<Void>> removeStaff(@PathVariable Integer orderId, @PathVariable Integer staffId) {
		orderService.removeStaff(orderId, staffId);
		return ResponseEntity.ok(ApiResponse.success("訂單:{%d} 移除指派人員:{%d}成功".formatted(orderId, staffId), null));
	}
	
}
