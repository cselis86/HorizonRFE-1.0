package com.horizon.view;

import com.horizonrent.frontend.dto.PagedPropertyResponse;
import com.horizonrent.frontend.dto.PropertyListResponse;
import com.horizonrent.frontend.service.PropertyApiService;
import com.vaadin.flow.component.UI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PropertyListViewTest {

    @Mock
    private PropertyApiService propertyApiService;

    private PropertyListView propertyListView;

    @BeforeEach
    void setUp() {
        UI.setCurrent(new UI());
    }

    private PagedPropertyResponse<PropertyListResponse> createMockResponse(int contentSize, int totalPages, int currentPage) {
        PagedPropertyResponse<PropertyListResponse> response = new PagedPropertyResponse<>();
        List<PropertyListResponse> properties = new ArrayList<>();
        for (int i = 0; i < contentSize; i++) {
            PropertyListResponse p = new PropertyListResponse();
            p.setId((long) i);
            p.setTitle("Property " + i);
            p.setCity("City " + i);
            p.setState("State " + i);
            p.setPrice(BigDecimal.valueOf(1000));
            p.setBedrooms(3);
            p.setBathrooms(2);
            p.setSquareFeet(1200);
            p.setPrimaryImageUrl("");
            properties.add(p);
        }
        response.setContent(properties);
        response.setTotalPages(totalPages);
        response.setCurrentPage(currentPage);
        return response;
    }

    @Test
    void testPropertyListRendersCorrectly() {
        when(propertyApiService.getAllProperties(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(createMockResponse(10, 2, 0));

        propertyListView = new PropertyListView(propertyApiService);

        assertEquals("property-list-view", propertyListView.getClassName());
        assertEquals(10, propertyListView.cardContainer.getComponentCount());
    }

    @Test
    void testEmptyStateIsShown() {
        when(propertyApiService.getAllProperties(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(createMockResponse(0, 0, 0));

        propertyListView = new PropertyListView(propertyApiService);

        assertTrue(propertyListView.emptyState.isVisible());
        assertEquals(0, propertyListView.cardContainer.getComponentCount());
    }

    @Test
    void testPaginatorIsUpdated() {
        when(propertyApiService.getAllProperties(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(createMockResponse(10, 5, 2));

        propertyListView = new PropertyListView(propertyApiService);

        assertEquals("Page 3 of 5", propertyListView.paginator.pageLabel.getText());
    }
}
