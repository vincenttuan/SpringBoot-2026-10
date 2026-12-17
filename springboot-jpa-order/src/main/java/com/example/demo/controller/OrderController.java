package com.example.demo.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.dto.CheckoutForm;
import com.example.demo.dto.OrderItemForm;
import com.example.demo.dto.QuantityForm;
import com.example.demo.service.OrderService;

import jakarta.validation.Valid;

/**
| 功能 | Spring 接收的方法 | 網址 | 隱藏欄位 |
=========================================
| 清單 | GET | /orders | 無 |
| 詳細 | GET | /orders/{orderId} | 無 |
| 建立空訂單 | POST | /orders | 無 |
| 加入明細 | POST | /orders/{orderId}/items | 無 |
| 刪除明細 | DELETE | /orders/{orderId}/items/{itemId}/delete | _method=DELETE |
| 修改數量 | PATCH | /orders/{orderId}/items/{itemId}/update | _method=PATCH |
| 指派人員 | POST | /orders/{orderId}/staffs | _method=PUT |
| 解除指派 | DELETE | /orders/{orderId}/staffs/{staffId} | _method=DELETE |
| 結帳 | POST | /orders/{orderId}/checkout | 無 |
| 取消訂單 | PATCH | /orders/{orderId}/cancel | _method=PATCH

| 狀態 | 明細增刪修改 | 結帳 | 取消 | 人員指派／解除 |
======================================================================
| PENDING_PAYMENT | 可以，且必須尚未開票 | 有明細且尚未開票時可以 | 可以 | 可以 |
| PAID | 不可以 | 不可重複結帳 | 可以，保留發票 | 可以 |
| CANCELLED | 不可以 | 不可以 | 不可重複取消 | 可以

*/
@Controller
@RequestMapping("/orders")
public class OrderController {
	
	@Autowired
	private OrderService orderService;
	
	// 訂單列表
	@GetMapping
	public String list(Model model, Principal principal) {
		model.addAttribute("orders", orderService.findAll());
		model.addAttribute("username", principal.getName());
		return "list";
	}
	
	// 指定訂單 + 細目
	@GetMapping("/{orderId}")
	public String orderDetail(@PathVariable Integer orderId, Model model) {
		model.addAttribute("order", orderService.findById(orderId));
		
		// 提供新增明細表單使用
		OrderItemForm orderItemForm = new OrderItemForm();
		orderItemForm.setQuantity(1);
		model.addAttribute("orderItemForm", orderItemForm);
		
		// 提供結帳時表單使用
		CheckoutForm checkoutForm= new CheckoutForm();
		model.addAttribute("checkoutForm", checkoutForm);
		
		return "detail";
	}
	
	// 新增訂單主檔(建立空訂單)
	@PostMapping
	public String create(Principal principal) {
		// Principal 裡面含有登入資訊
		String username = principal.getName();
		
		Integer orderId = orderService.createEmpty(username);
		
		// 建立成功, 進入訂單詳細頁
		return "redirect:/orders/" + orderId;
	}
	
	// 將商品明細加入到指定訂單
	@PostMapping("/{orderId}/items")
	public String addItem(@PathVariable Integer orderId, OrderItemForm orderItemForm) {
		// 加入明細
		orderService.addItem(orderId, orderItemForm);
		
		// 建立商品明細成功, 重新進入訂單詳細頁
		return "redirect:/orders/" + orderId;
	}
	
	// 指派人員給訂單
	@PostMapping("/{orderId}/staffs")
	public String addStaff(@PathVariable Integer orderId, @RequestParam Integer staffId) {
		// 加入人員
		orderService.addStaff(orderId, staffId);
		
		// 加入人員成功, 重新進入訂單詳細頁
		return "redirect:/orders/" + orderId;
		
	}
	
	// 結帳: 更新訂單狀態
	@PostMapping("/{orderId}/checkout")
	public String checkout(@PathVariable Integer orderId, CheckoutForm checkoutForm) {
		// 結帳
		orderService.checkout(orderId, checkoutForm);
		
		// 結帳成功, 重新進入訂單詳細頁
		return "redirect:/orders/" + orderId;
		
	}
	
	// 刪除明細: /orders/{orderId}/items/{itemId}/delete
	@DeleteMapping("/{orderId}/items/{itemId}/delete")
	public String deleteItem(@PathVariable Integer orderId, @PathVariable Integer itemId) {
		// 刪除明細
		orderService.removeItem(orderId, itemId);
		
		// 刪除明細成功, 重新進入訂單詳細頁
		return "redirect:/orders/" + orderId;
	}
	
	// 修改數量 /orders/{orderId}/items/{itemId}/update
	@PatchMapping("/{orderId}/items/{itemId}/update")
	public String updateQty(@PathVariable Integer orderId,
			@PathVariable Integer itemId,
			QuantityForm quantityForm) {
		
		// 修改數量
		orderService.updateQuantity(orderId, itemId, quantityForm.getQuantity());
		
		// 修改數量成功, 重新進入訂單詳細頁
		return "redirect:/orders/" + orderId;
	}
	
	// 解除指派 /orders/{orderId}/staffs/{staffId}
	@DeleteMapping("/{orderId}/staffs/{staffId}")
	public String removeStaff(@PathVariable Integer orderId, @PathVariable Integer staffId) {
		
		// 解除指派
		orderService.removeStaff(orderId, staffId);
		
		// 解除指派成功, 重新進入訂單詳細頁
		return "redirect:/orders/" + orderId;
	}
	
}



