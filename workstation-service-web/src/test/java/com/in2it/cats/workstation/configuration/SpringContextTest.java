package com.in2it.cats.workstation.configuration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpringContextTest {

    @Mock
    private ApplicationContext applicationContext;

    @Test
    void shouldSetAndGetBeanFromStaticContext() {
        // given
        SpringContext springContext = new SpringContext();
        springContext.setApplicationContext(applicationContext);

        String expectedBean = "testBean";
        when(applicationContext.getBean(String.class)).thenReturn(expectedBean);

        // when
        String actualBean = SpringContext.getBean(String.class);

        // then
        assertEquals(expectedBean, actualBean);
    }
}
