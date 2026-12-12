// Fact.java — xUnit's [Fact]: a test method with no parameters
package SNOBOL4.Tests;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) public @interface Fact { }
