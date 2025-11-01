package com.horizon.view;

import com.horizonrent.frontend.dto.Address;
import com.horizonrent.frontend.dto.Amenity;
import com.horizonrent.frontend.dto.PropertyDetailResponse;
import com.horizonrent.frontend.dto.PropertyImage;
import com.horizonrent.frontend.dto.PropertyStatus;
import com.horizonrent.frontend.dto.PropertyType;
import com.horizonrent.frontend.exception.PropertyNotFoundException;
import com.horizonrent.frontend.service.PropertyApiService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.router.BeforeEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PropertyDetailViewTest {

    @Mock
    private PropertyApiService propertyApiService;

    private PropertyDetailView propertyDetailView;

    @BeforeEach
    void setUp() {
        UI.setCurrent(mock(UI.class));
    }

    private PropertyDetailResponse createMockProperty() {
        PropertyDetailResponse property = new PropertyDetailResponse();
        property.setId(1L);
        property.setTitle("Test Property");
        property.setDescription("This is a test property.");
        property.setPrice(BigDecimal.valueOf(2500));
        property.setBedrooms(3);
        property.setBathrooms(2);
        property.setSquareFeet(1500);
        property.setPropertyType(PropertyType.APARTMENT);
        property.setStatus(PropertyStatus.AVAILABLE);

        Address address = new Address();
        address.setStreet("123 Test St");
        address.setCity("Test City");
        address.setState("TS");
        address.setZipCode("12345");
        address.setCountry("Testland");
        property.setAddress(address);

        PropertyImage image1 = new PropertyImage();
        image1.setUrl("http://example.com/image1.jpg");
        image1.setDescription("Image 1");
        PropertyImage image2 = new PropertyImage();
        image2.setUrl("http://example.com/image2.jpg");
        image2.setDescription("Image 2");
        property.setImages(Arrays.asList(image1, image2));

        Amenity amenity1 = new Amenity();
        amenity1.setName("Pool");
        Amenity amenity2 = new Amenity();
        amenity2.setName("Gym");
        property.setAmenities(Arrays.asList(amenity1, amenity2));

        property.setCreatedAt(LocalDateTime.now());
        property.setUpdatedAt(LocalDateTime.now());
        return property;
    }

    @Test
    void testPropertyDetailRendersCorrectly() {
        PropertyDetailResponse mockProperty = createMockProperty();
        when(propertyApiService.getPropertyById(anyLong())).thenReturn(mockProperty);

        propertyDetailView = new PropertyDetailView(propertyApiService);
        propertyDetailView.setParameter(mock(BeforeEvent.class), 1L);

        assertEquals("property-detail-view", propertyDetailView.getClassName());
        // Further assertions can be added to check content of the view
    }

    @Test
    void testPropertyNotFound() {
        when(propertyApiService.getPropertyById(anyLong())).thenThrow(new PropertyNotFoundException("Not found"));

        propertyDetailView = new PropertyDetailView(propertyApiService);
        propertyDetailView.setParameter(mock(BeforeEvent.class), 1L);

        assertTrue(propertyDetailView.errorDisplay.isVisible());
        assertEquals("Property not found.", propertyDetailView.errorDisplay.getText());
    }

    @Test
    void testBackButtonClickNavigatesToList() {
        PropertyDetailResponse mockProperty = createMockProperty();
        when(propertyApiService.getPropertyById(anyLong())).thenReturn(mockProperty);

        propertyDetailView = new PropertyDetailView(propertyApiService);
        propertyDetailView.setParameter(mock(BeforeEvent.class), 1L);

        // Simulate click on back button
        propertyDetailView.content.getChildren()
                .filter(component -> component instanceof Button && ((Button) component).getText().equals("Back to List"))
                .findFirst()
                .map(component -> (Button) component)
                .ifPresent(button -> button.click());

        verify(UI.getCurrent()).navigate("properties");
    }
}