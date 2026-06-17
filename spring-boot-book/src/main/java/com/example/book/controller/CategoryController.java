package com.example.book.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.book.entity.Category;
import com.example.common.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类管理控制器
 * 
 * 提供图书分类的增删改查功能
 * 
 * @author example
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController extends ServiceImpl<com.example.book.mapper.CategoryMapper, Category> {

    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);

    /**
     * 获取所有分类列表
     * 
     * @return 分类列表
     */
    @GetMapping
    public Result<List<Category>> getCategoryList() {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getStatus, 1); // 只查询启用的分类
        queryWrapper.orderByAsc(Category::getSortOrder);
        List<Category> categories = this.list(queryWrapper);
        return Result.success(categories);
    }

    /**
     * 获取分类树形结构
     * 
     * @return 分类树
     */
    @GetMapping("/tree")
    public Result<List<Category>> getCategoryTree() {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getStatus, 1);
        queryWrapper.orderByAsc(Category::getSortOrder);
        List<Category> allCategories = this.list(queryWrapper);
        
        // 构建树形结构
        List<Category> rootCategories = allCategories.stream()
                .filter(category -> category.getParentId() == 0)
                .toList();
        
        return Result.success(rootCategories);
    }

    /**
     * 分页查询分类列表（管理员）
     * 
     * @param page 页码（默认1）
     * @param size 每页大小（默认10）
     * @param name 分类名称（模糊查询）
     * @return 分类分页数据
     */
    @GetMapping("/page")
    public Result<Page<Category>> getCategoryPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        
        Page<Category> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like(Category::getName, name);
        }
        
        queryWrapper.orderByAsc(Category::getSortOrder);
        
        Page<Category> categoryPage = this.page(pageParam, queryWrapper);
        return Result.success(categoryPage);
    }

    /**
     * 获取分类详情
     * 
     * @param id 分类ID
     * @return 分类信息
     */
    @GetMapping("/{id}")
    public Result<Category> getCategoryDetail(@PathVariable Long id) {
        Category category = this.getById(id);
        if (category == null) {
            return Result.fail("分类不存在");
        }
        return Result.success(category);
    }

    /**
     * 创建分类
     * 
     * @param category 分类信息
     * @return 创建后的分类
     */
    @PostMapping
    public Result<Category> createCategory(@RequestBody Category category) {
        // 检查分类名称是否已存在
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getName, category.getName());
        if (this.count(queryWrapper) > 0) {
            return Result.fail("分类名称已存在");
        }
        
        // 设置默认值
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getLevel() == null) {
            category.setLevel(1);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        
        this.save(category);
        return Result.success(category, "分类创建成功");
    }

    /**
     * 更新分类信息
     * 
     * @param id 分类ID
     * @param category 分类信息
     * @return 更新后的分类
     */
    @PutMapping("/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        Category existingCategory = this.getById(id);
        if (existingCategory == null) {
            return Result.fail("分类不存在");
        }
        
        // 检查分类名称是否与其他分类重复
        if (category.getName() != null && !category.getName().equals(existingCategory.getName())) {
            LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Category::getName, category.getName());
            queryWrapper.ne(Category::getId, id);
            if (this.count(queryWrapper) > 0) {
                return Result.fail("分类名称已被其他分类使用");
            }
        }
        
        category.setId(id);
        this.updateById(category);
        return Result.success(this.getById(id), "分类更新成功");
    }

    /**
     * 删除分类
     * 
     * @param id 分类ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        Category category = this.getById(id);
        if (category == null) {
            return Result.fail("分类不存在");
        }
        
        // 检查是否有子分类
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getParentId, id);
        if (this.count(queryWrapper) > 0) {
            return Result.fail("该分类下有子分类，无法删除");
        }
        
        this.removeById(id);
        return Result.success(null, "分类删除成功");
    }

    /**
     * 启用分类
     * 
     * @param id 分类ID
     * @return 操作结果
     */
    @PostMapping("/{id}/enable")
    public Result<Void> enableCategory(@PathVariable Long id) {
        Category category = this.getById(id);
        if (category == null) {
            return Result.fail("分类不存在");
        }
        
        category.setStatus(1);
        this.updateById(category);
        return Result.success(null, "分类启用成功");
    }

    /**
     * 禁用分类
     * 
     * @param id 分类ID
     * @return 操作结果
     */
    @PostMapping("/{id}/disable")
    public Result<Void> disableCategory(@PathVariable Long id) {
        Category category = this.getById(id);
        if (category == null) {
            return Result.fail("分类不存在");
        }
        
        category.setStatus(0);
        this.updateById(category);
        return Result.success(null, "分类禁用成功");
    }

}