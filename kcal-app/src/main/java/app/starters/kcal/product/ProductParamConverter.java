package app.starters.kcal.product;

import app.starters.schema.kcal.product.ProductSortBy;
import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

@Provider
public class ProductParamConverter implements ParamConverterProvider {

    @Override
    @SuppressWarnings("unchecked")
    public <T> ParamConverter<T> getConverter(final Class<T> rawType,
                                              final Type genericType,
                                              final Annotation[] annotations) {
        if (rawType.equals(ProductSortBy.class)) {
            return (ParamConverter<T>) new ParamConverter<ProductSortBy>() {
                @Override
                public ProductSortBy fromString(final String value) {
                    return ProductSortBy.fromString(value);
                }

                @Override
                public String toString(ProductSortBy value) {
                    return value.sortBy;
                }
            };
        }

        return null;
    }
}
