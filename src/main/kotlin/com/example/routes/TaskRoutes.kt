package com.example.routes

import com.example.models.*
import com.example.services.CachedTaskService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class ValidationErrorResponse(val errors: List<ValidationError>)

@Serializable
data class ErrorResponse(val message: String)

fun Route.taskRoutes(taskService: CachedTaskService) {
    route("/api/tasks") {
        get {
            when (val result = taskService.getAllTasks()) {
                is ServiceResult.Success -> call.respond(result.data)
                is ServiceResult.ValidationFailure -> call.respond(
                    HttpStatusCode.BadRequest,
                    ValidationErrorResponse(result.errors)
                )
                is ServiceResult.NotFound -> call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse(result.message)
                )
                is ServiceResult.Error -> call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse(result.message)
                )
            }
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
                return@get
            }
            when (val result = taskService.getTask(id)) {
                is ServiceResult.Success -> call.respond(result.data)
                is ServiceResult.ValidationFailure -> call.respond(
                    HttpStatusCode.BadRequest,
                    ValidationErrorResponse(result.errors)
                )
                is ServiceResult.NotFound -> call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse(result.message)
                )
                is ServiceResult.Error -> call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse(result.message)
                )
            }
        }

        post {
            val request = call.receive<CreateTaskRequest>()
            when (val result = taskService.createTask(request)) {
                is ServiceResult.Success -> call.respond(HttpStatusCode.Created, result.data)
                is ServiceResult.ValidationFailure -> call.respond(
                    HttpStatusCode.BadRequest,
                    ValidationErrorResponse(result.errors)
                )
                is ServiceResult.NotFound -> call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse(result.message)
                )
                is ServiceResult.Error -> call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse(result.message)
                )
            }
        }

        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
                return@put
            }
            val request = call.receive<CreateTaskRequest>()
            when (val result = taskService.updateTask(id, request)) {
                is ServiceResult.Success -> call.respond(result.data)
                is ServiceResult.ValidationFailure -> call.respond(
                    HttpStatusCode.BadRequest,
                    ValidationErrorResponse(result.errors)
                )
                is ServiceResult.NotFound -> call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse(result.message)
                )
                is ServiceResult.Error -> call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse(result.message)
                )
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
                return@delete
            }
            when (val result = taskService.deleteTask(id)) {
                is ServiceResult.Success -> call.respond(HttpStatusCode.NoContent)
                is ServiceResult.ValidationFailure -> call.respond(
                    HttpStatusCode.BadRequest,
                    ValidationErrorResponse(result.errors)
                )
                is ServiceResult.NotFound -> call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse(result.message)
                )
                is ServiceResult.Error -> call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse(result.message)
                )
            }
        }
    }
}
