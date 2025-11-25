package com.dlucaiwen;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StackTest {

    @Test
    void testStack() {
        Stack stack = new Stack();
        stack.push(3);
        stack.push(0);
        stack.push(1);
        stack.push(1);
        stack.pop();
        System.out.println(stack.getMin());
    }

}