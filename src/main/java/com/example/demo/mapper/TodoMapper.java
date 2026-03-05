package com.example.demo.mapper;

import com.example.demo.model.Todo;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface TodoMapper {

    List<Todo> findAll();

    Todo findById(@Param("id") Long id);

    int insert(Todo todo);

    int update(Todo todo);

    int deleteById(@Param("id") Long id);
}
