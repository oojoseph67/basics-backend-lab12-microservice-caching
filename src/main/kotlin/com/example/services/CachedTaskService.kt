package com.example.services

import com.example.cache.TaskCache
import com.example.models.*
import com.example.repositories.TaskRepository

class CachedTaskService(
    private val repository: TaskRepository,
    private val cache: TaskCache
) {

    fun getTask(id: Int): ServiceResult<Task> {
        // Try cache first
        val cached = cache.get(id)
        if (cached != null) {
            return ServiceResult.Success(cached)
        }

        // Cache miss: fetch from repository
        val task = repository.findById(id)
        return if (task != null) {
            cache.put(id, task)
            ServiceResult.Success(task)
        } else {
            ServiceResult.NotFound("Task with id $id not found")
        }
    }

    fun createTask(request: CreateTaskRequest): ServiceResult<Task> {
        val errors = validate(request)
        if (errors.isNotEmpty()) {
            return ServiceResult.ValidationFailure(errors)
        }
        val task = repository.create(
            request.title,
            request.description,
            request.priority
        )
        cache.put(task.id, task)
        return ServiceResult.Success(task)
    }

    fun updateTask(id: Int, request: CreateTaskRequest): ServiceResult<Task> {
        val errors = validate(request)
        if (errors.isNotEmpty()) {
            return ServiceResult.ValidationFailure(errors)
        }
        val updated = repository.update(
            id,
            request.title,
            request.description,
            request.priority
        )
        return if (updated != null) {
            cache.put(id, updated)
            ServiceResult.Success(updated)
        } else {
            ServiceResult.NotFound("Task with id $id not found")
        }
    }

    fun deleteTask(id: Int): ServiceResult<Unit> {
        return if (repository.delete(id)) {
            cache.invalidate(id)
            ServiceResult.Success(Unit)
        } else {
            ServiceResult.NotFound("Task with id $id not found")
        }
    }

    fun getAllTasks(): ServiceResult<List<Task>> {
        return ServiceResult.Success(repository.findAll())
    }

    fun getCacheStats(): Map<String, Any> = cache.getStats()

    private fun validate(request: CreateTaskRequest): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()
        if (request.title.isBlank()) {
            errors.add(ValidationError("title", "Title cannot be blank"))
        }
        if (request.title.length > 100) {
            errors.add(ValidationError("title", "Title cannot exceed 100 characters"))
        }
        if (request.description.length > 1000) {
            errors.add(ValidationError("description", "Description cannot exceed 1000 characters"))
        }
        if (request.priority !in 1..5) {
            errors.add(ValidationError("priority", "Priority must be between 1 and 5"))
        }
        return errors
    }
}
