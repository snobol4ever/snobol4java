// Theory.java — xUnit's [Theory]: a test method run once per @InlineData
package SNOBOL4.Tests;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) public @interface Theory { }
