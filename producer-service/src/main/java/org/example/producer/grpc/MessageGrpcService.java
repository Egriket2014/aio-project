package org.example.producer.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.producer.dto.CreateMessageRequest;
import org.example.producer.dto.CreateMessageResponse;
import org.example.producer.service.MessageService;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class MessageGrpcService extends MessageServiceGrpc.MessageServiceImplBase {

    private final MessageService messageService;
    private final Validator validator;

    @Override
    public void createMessage(CreateMessageGrpcRequest request,
                              StreamObserver<CreateMessageGrpcResponse> responseObserver) {
        CreateMessageRequest command = new CreateMessageRequest(
                request.getText(),
                request.hasCopies() ? request.getCopies() : null
        );

        Set<ConstraintViolation<CreateMessageRequest>> violations = validator.validate(command);
        if (!violations.isEmpty()) {
            String description = violations.stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(description).asRuntimeException());
            return;
        }

        try {
            CreateMessageResponse result = messageService.create(command);
            CreateMessageGrpcResponse response = CreateMessageGrpcResponse.newBuilder()
                    .setRequestId(result.requestId().toString())
                    .addAllMessageIds(result.messageIds().stream().map(UUID::toString).toList())
                    .setCopies(result.copies())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (IllegalArgumentException exception) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(exception.getMessage()).asRuntimeException());
        } catch (Exception exception) {
            log.error("Failed to create message via gRPC", exception);
            responseObserver.onError(
                    Status.INTERNAL.withDescription("Failed to create message").asRuntimeException());
        }
    }
}
