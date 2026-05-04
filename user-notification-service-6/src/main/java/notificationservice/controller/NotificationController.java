package notificationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import notificationservice.assembler.NotificationResponseModelAssembler;
import notificationservice.dto.ApiErrorResponse;
import notificationservice.dto.NotificationAcceptedResponse;
import notificationservice.dto.SendNotificationRequest;
import notificationservice.service.NotificationCommand;
import notificationservice.service.NotificationDispatchService;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST-контроллер для ручной отправки уведомлений по электронной почте.
 */
@Tag(
        name = "Уведомления",
        description = "Операции для отправки email-уведомлений"
)
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationDispatchService notificationDispatchService;
    private final NotificationResponseModelAssembler notificationResponseModelAssembler;

    public NotificationController(NotificationDispatchService notificationDispatchService,
                                  NotificationResponseModelAssembler notificationResponseModelAssembler) {
        this.notificationDispatchService = notificationDispatchService;
        this.notificationResponseModelAssembler = notificationResponseModelAssembler;
    }

    /**
     * Отправляет email-уведомление по входным данным запроса.
     *
     * @param request данные для отправки уведомления
     * @return ответ о принятии уведомления в обработку с HATEOAS-ссылками
     */
    @Operation(
            summary = "Отправить email-уведомление",
            description = "Отправляет email-уведомление по переданному адресу и типу операции."
    )
    @ApiResponse(
            responseCode = "202",
            description = "Уведомление принято в обработку",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = NotificationAcceptedResponse.class)
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Некорректное тело запроса",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ApiErrorResponse.class)
            )
    )
    @ApiResponse(
            responseCode = "503",
            description = "Сервис отправки уведомлений временно недоступен",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ApiErrorResponse.class)
            )
    )
    @PostMapping(
            value = "/email",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.ACCEPTED)
    public EntityModel<NotificationAcceptedResponse> sendEmailNotification(
            @Valid @RequestBody SendNotificationRequest request) {
        notificationDispatchService.dispatch(new NotificationCommand(request.email(), request.operation()));
        NotificationAcceptedResponse response = new NotificationAcceptedResponse(
                "Уведомление принято в обработку.",
                request.email(),
                request.operation()
        );
        return notificationResponseModelAssembler.toModel(response);
    }
}
