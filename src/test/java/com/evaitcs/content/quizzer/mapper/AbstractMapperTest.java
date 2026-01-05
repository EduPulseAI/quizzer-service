package com.evaitcs.content.quizzer.mapper;


import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = MapperTestConfig.class)
public abstract class AbstractMapperTest<Mapper> {

    @Autowired
    protected Mapper mapper;

}
