package com.epiis.hire;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.beans.factory.annotation.Autowired;

@SpringBootTest
class HireApplicationTests {

	@Autowired
	private com.epiis.hire.repository.RepositoryCompany repositoryCompany;

	@Test
	void contextLoads() {
	}

	@Test
	void printCompanies() {
		repositoryCompany.findAll().forEach(c -> {
			System.out.println("DEBUG_COMPANY: id=" + c.getIdCompany() + ", name=" + c.getName() + ", ruc=" + c.getRuc() + ", phone=" + c.getPhone() + ", logoUrl=" + (c.getLogoUrl() != null ? c.getLogoUrl().substring(0, Math.min(50, c.getLogoUrl().length())) : null) + ", bannerUrl=" + (c.getBannerUrl() != null ? c.getBannerUrl().substring(0, Math.min(50, c.getBannerUrl().length())) : null));
		});
	}

}
