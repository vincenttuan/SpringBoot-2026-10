package com.example.demo.service;

import java.nio.file.AccessDeniedException;
import java.security.Principal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CheckoutForm;
import com.example.demo.dto.OrderDto;
import com.example.demo.dto.OrderItemForm;
import com.example.demo.model.Invoice;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.Product;
import com.example.demo.model.Staff;
import com.example.demo.model.User;
import com.example.demo.repository.InvoiceRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.StaffRepository;
import com.example.demo.repository.UserRepository;

@Service
@Transactional // 所有方法都會加入 @Transactional
public class OrderService {
	
	@Autowired
	private OrderRepository orderRepository;
	
	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private StaffRepository staffRepository;
	
	@Autowired
	private InvoiceRepository invoiceRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	// 取得登入資料
	private Authentication getCurrentAuthentication() {
		
		// 跟 springsecurity 要資料
		// SecurityContextHolder: 安全上下文持有者
		// getAuthentication(): 取得認證物件(帳號, 角色 ...)
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		
		// 判斷是否有認證物件
		if(authentication == null || !authentication.isAuthenticated()) {
			throw new RuntimeException("請先登入");
		}
		
		return authentication;
	}
	
	// 是否是 ROLE_ADMIN 的角色
	private boolean isAdmin(Authentication authentication) {
		return authentication.getAuthorities().stream()
							 .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
		
	}
	
	
	// 建立空訂單(空訂單 = 沒有明細), 回傳訂單編號
	public Integer createEmpty(String username) {
		// username 是否就是合法的 ?
		Authentication authentication = getCurrentAuthentication();
		
		// username 是否與登入帳號一致
		if(!authentication.getName().equals(username)) {
			throw new RuntimeException("只能以自己的帳號建立訂單");
		}
		
		// 取得 User 資料
		User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("帳號不存在"));
		
		Order order = new Order(); // 建立訂單
		order.setUser(user); // 設定使用者
		
		Order savedOrder = orderRepository.save(order);
		return savedOrder.getId();
	}
	
	// 查詢全部訂單, 每一筆訂單都要轉成 OrderDto
	@Transactional(readOnly = true)
	public List<OrderDto> findAll() {
		//return orderRepository.findAllWithItems().stream().map(this::toOrderDto).toList();
		
		// 取得當下認證資料
		Authentication authentication = getCurrentAuthentication();
		
		// 判斷是否是 ADMIN
		if(isAdmin(authentication)) {
			return orderRepository.findAllWithItems().stream().map(this::toOrderDto).toList();
		}
		
		// 一般使用者
		String username = authentication.getName();
		return orderRepository.findAllByUsernameWithItems(username).stream().map(this::toOrderDto).toList();
		
	}
	
	@Transactional(readOnly = true)
	public OrderDto findById(Integer orderId) {
		return toOrderDto(getOrder(orderId));
	}
	
	// 加入一筆商品明細
	public void addItem(Integer orderId, OrderItemForm orderItemForm) {
		Order order = getOrder(orderId);
		checkEditable(order);
		
		// 將 orderItemForm 轉 OrderItem
		OrderItem item = buildItem(orderItemForm);
		
		// 將 item 加入到 order 中
		order.addItem(item);
		
	}
	
	// 加入指定人員
	public void addStaff(Integer orderId, Integer staffId) {
		Order order = getOrder(orderId);
		
		// 找到 Staff
		Staff staff = staffRepository.findById(staffId).orElseThrow(() -> new NoSuchElementException("查無處理人員"));
		
		// 加入到 order
		order.addStaff(staff);
		
	}
	
	// 結帳
	public void checkout(Integer orderId, CheckoutForm checkoutForm) {
		Order order = getOrder(orderId);
		checkEditable(order);
		
		// 訂單狀態: 已結帳
		order.setStatus(OrderStatus.PAID);
		
		// 發票號碼
		String invoiceNo = checkoutForm.getInvoiceNo();
		
		// 建立發票檔
		Invoice invoice = new Invoice();
		invoice.setInvoiceNo(invoiceNo);
		invoice.setOrder(order); // 由 invoice 維護與 order 之間的關聯
		
		// 先把發票檔存到資料庫
		invoiceRepository.save(invoice);
		
	}
	
	// 刪除明細
	public void removeItem(Integer orderId, Integer itemId) {
		Order order = getOrder(orderId);
		checkEditable(order);
		
		// 取得 OrderItem
		OrderItem item = getItem(order, itemId);
		order.removeItem(item); // 移除項目
	}
	
	// 修改數量
	public void updateQuantity(Integer orderId, Integer itemId, Integer qty) {
		Order order = getOrder(orderId);
		checkEditable(order);
		
		// 取得 item 物件
		OrderItem item = getItem(order, itemId);
		// 設定數量
		item.setQuantity(qty);
		
	}
	
	// 解除指派
	public void removeStaff(Integer orderId, Integer staffId) {
		Order order = getOrder(orderId);
		// 解除指派
		order.getStaffs().removeIf(staff -> staff.getId().equals(staffId));
	}
	
	// 取消訂單, 改變訂單狀態
	public void cancelOrder(Integer orderId) {
		Order order = getOrder(orderId);
		if(order.getStatus() == OrderStatus.CANCELLED) {
			throw new IllegalStateException("此筆訂單已經取消");
		}
		order.setStatus(OrderStatus.CANCELLED); // 改變訂單狀態
	}
	
	// ---------- 以下是共用的小方法 ----------
	
	// 查出訂單, 找不到就停止
	private Order getOrder(Integer orderId) {
		//return orderRepository.findByIdWithItems(orderId)
		//					  .orElseThrow(() -> new NoSuchElementException("查無訂單"));
		
		// 1.取得認證資料
		Authentication authentication = getCurrentAuthentication();
		
		// 2.查詢訂單
		Order order = orderRepository.findByIdWithItems(orderId).orElseThrow(() -> new NoSuchElementException("查無訂單"));
		
		// 3.管理員可以取得任何訂單
		if(isAdmin(authentication)) {
			return order;
		}
		
		// 4.一般使用者: 只能取自己的訂單
		User owner = order.getUser();
		
		// 5. 判斷 owner 的 username 是否與 authentication.getName() 一樣
		//    判斷 訂單的使用者 是否與 登入的使用者 一樣
		
		if(owner == null || !authentication.getName().equals(owner.getUsername())) {
			throw new RuntimeException("你沒有權限存取此訂單");
		}
		
		return order;
	}
	
	// 在指定訂單中找明細
	private OrderItem getItem(Order order, Integer itemId) {
		return order.getItems().stream()
					.filter(item -> item.getId().equals(itemId))
					.findFirst()
					.orElseThrow(() -> new NoSuchElementException("查無這張訂單的指定明細"));
	}
	
	// 修改, 刪除或結帳前的共用檢查
	// 判斷訂單狀態是否是 PENDING_PAYMENT ?
	private void checkEditable(Order order) {
		if(order.getStatus() != OrderStatus.PENDING_PAYMENT || order.getInvoice() != null) {
			throw new IllegalStateException("只有在待付款或未開立發票可以進行此操作!");
		}
	}
	
	// 查商品, 建立明細, 單價由後端資料庫決定
	private OrderItem buildItem(OrderItemForm form) {
		Product product = productRepository.findById(form.getProductId())
									.orElseThrow(() -> new NoSuchElementException("查無商品"));
		
		if(product.getPrice() == null || product.getPrice() < 0) {
			throw new IllegalStateException("商品價格不合法");
		}
		
		OrderItem item = new OrderItem();
		item.setProduct(product);
		item.setQuantity(form.getQuantity());
		item.setUnitPrice(product.getPrice());
		
		return item;
	}
	
	// 轉換一位處理人員
	// Staff 轉 OrderDto.StaffDto
	private OrderDto.StaffDto toStaffDto(Staff staff) {
		return new OrderDto.StaffDto(staff.getId(), staff.getName());
	}
	
	// 轉換一筆明細
	// OrderItem 轉 OrderDto.ItemDto
	private OrderDto.ItemDto toItemDto(OrderItem item) {
		// 計算 subTotal
		Long subTotal = (long)item.getUnitPrice() * item.getQuantity();
		
		return new OrderDto.ItemDto(item.getId(), 
				item.getProduct().getId(), 
				item.getProduct().getName(), 
				item.getQuantity(), 
				item.getUnitPrice(), 
				subTotal);
	}
	
	// 轉換一筆訂單
	// Order 轉 OrderDto
	private OrderDto toOrderDto(Order order) {
		
		List<OrderDto.StaffDto> staffs = order.getStaffs().stream().map(this::toStaffDto).toList();
		
		List<OrderDto.ItemDto> items = order.getItems().stream().map(this::toItemDto).toList();
		
		long total = items.stream().mapToLong(OrderDto.ItemDto::getSubTotal).sum();
		
		String invoiceNo = order.getInvoice() == null ? null : order.getInvoice().getInvoiceNo();
		
		// 取得訂單的所有權人
		User owner = order.getUser();
		
		// 取得訂單所有權人的名稱
		String ownerUsername = owner == null ? null : owner.getUsername();
		
		return new OrderDto(order.getId(), 
				order.getStatus(), 
				total, 
				invoiceNo, 
				ownerUsername,
				items, 
				staffs);
	}

	
}









