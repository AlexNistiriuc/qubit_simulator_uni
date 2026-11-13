package org.example.qubit;

import java.lang.annotation.*;

/** Small offline test marker; not JUnit. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Test {}
