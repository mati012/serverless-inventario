package com.example.functions.warehouse.functions;

import com.example.functions.warehouse.dto.Requests.IdRequest;
import com.example.functions.warehouse.model.Warehouse;
import com.example.functions.warehouse.repo.WarehouseRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@Configuration
public class WarehouseFunctions {

  private final WarehouseRepository repo;

  public WarehouseFunctions(WarehouseRepository repo) { this.repo = repo; }

  @Bean
  public Supplier<List<Warehouse>> listWarehouses() {
    return () -> repo.findAll();
  }

  @Bean
  public Function<IdRequest, Warehouse> getWarehouseById() {
    return (req) -> {
      if (req == null || req.id == null) throw new IllegalArgumentException("id requerido");
      Optional<Warehouse> w = repo.findById(req.id);
      return w.orElse(null);
    };
  }

  @Bean
  public Function<Warehouse, Warehouse> createWarehouse() {
    return (w) -> {
      if (w == null) throw new IllegalArgumentException("body requerido");
      if (w.nombre == null || w.nombre.isBlank()) throw new IllegalArgumentException("nombre requerido");
      return repo.insert(w);
    };
  }

  @Bean
  public Function<Warehouse, Warehouse> updateWarehouse() {
    return (w) -> {
      if (w == null || w.id == null) throw new IllegalArgumentException("id requerido");
      return repo.update(w);
    };
  }

  @Bean
  public Function<IdRequest, Void> deleteWarehouse() {
    return (req) -> {
      if (req == null || req.id == null) throw new IllegalArgumentException("id requerido");
      repo.deleteById(req.id);
      return null;
    };
  }
}
