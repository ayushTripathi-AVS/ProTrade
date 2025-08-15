package com.stockTrck.repository;

import com.stockTrck.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByTickerSymbolIgnoreCaseOrderByOrderDateDesc(String tickerSymbol);
    
    List<Order> findByStatusOrderByOrderDateDesc(Order.OrderStatus status);
    
    List<Order> findByOrderTypeOrderByOrderDateDesc(Order.OrderType orderType);
}
