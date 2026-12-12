package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.config.SecurityConfig;
import com.tennis.tennisbooking.controller.AdminBookingController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminBookingController.class)
@Import(SecurityConfig.class)
class BookingUndoSecurityTest {
	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private BookingService bookingService;

	@Test
	void adminWithCsrfCanUndo() throws Exception {
		mvc.perform(post("/admin/bookings/10/undo").with(user("admin").roles("ADMIN")).with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/bookings"));
		verify(bookingService).undoDecision(10L);
	}

	@Test
	void customerAndRequestsWithoutCsrfAreForbidden() throws Exception {
		mvc.perform(post("/admin/bookings/10/undo").with(user("customer").roles("CUSTOMER")).with(csrf()))
				.andExpect(status().isForbidden());
		mvc.perform(post("/admin/bookings/10/undo").with(user("admin").roles("ADMIN")))
				.andExpect(status().isForbidden());
		verifyNoInteractions(bookingService);
	}
}
