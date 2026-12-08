package com.example.demo.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
操作	                HTTP	網址
==================================================================
新增訂單     	        POST	/api/orders
查詢所有訂單	        GET	    /api/orders
查詢一張訂單	        GET	    /api/orders/{orderId}
加入明細	            POST	/api/orders/{orderId}/items
修改明細數量	        PATCH	/api/orders/{orderId}/items/{itemId}
刪除明細	            DELETE	/api/orders/{orderId}/items/{itemId}
取消訂單               PATCH   /api/orders/{orderId}/cancel
結帳、開立發票	        POST	/api/orders/{orderId}/checkout
指派人員	            POST	/api/orders/{orderId}/staffs/{staffId}
解除指派	            DELETE	/api/orders/{orderId}/staffs/{staffId}
==================================================================
*/

@RestController
@RequestMapping("/api/orders")
public class RestOrderController {
	
	
}
