package com.jws.task.mapper;

import com.jws.task.dto.TaskRequest;
import com.jws.task.dto.TaskResponse;
import com.jws.task.model.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TaskMapper {

    TaskResponse toResponse(Task task);

    @Mapping(target = "id", ignore = true)
    Task toEntity(TaskRequest taskRequest);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromRequest(TaskRequest taskRequest, @MappingTarget Task task);
}