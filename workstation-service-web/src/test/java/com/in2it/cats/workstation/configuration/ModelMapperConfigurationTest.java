package com.in2it.cats.workstation.configuration;

import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = ModelMapperConfiguration.class)
class ModelMapperConfigurationTest {

    @Autowired
    private ModelMapper modelMapper;

    @Test
    void shouldCreateModelMapperBean() {
        assertNotNull(modelMapper);
        assertEquals(ModelMapper.class, modelMapper.getClass());
    }
}
