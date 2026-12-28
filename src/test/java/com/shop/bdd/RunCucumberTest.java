package com.shop.bdd;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(features = "classpath:features", glue = "com.shop.bdd", plugin = {"pretty", "html:reports/cucumber.html"})
public class RunCucumberTest extends AbstractTestNGCucumberTests {}
