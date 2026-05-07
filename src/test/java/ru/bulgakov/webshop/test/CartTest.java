package ru.bulgakov.webshop.test;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import ru.bulgakov.webshop.TestBase;
import ru.bulgakov.webshop.steps.AuthSteps;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.bulgakov.webshop.config.Config.WEB_SHOP_URL;

public class CartTest  extends TestBase {
  private final AuthSteps authSteps = new AuthSteps();

  @BeforeEach
  void beforeEach() {
    authSteps.registerNewUser();
  }

  @Test
  @Tags({@Tag("UI"), @Tag("positive")})
  void addItemToCartTest() {
    open(WEB_SHOP_URL);
    $$("ul.top-menu li a").get(1).hover();
    $(byText("Desktops")).click();
    $$("div.product-grid div").get(0).click();

    String itemName = $("[itemprop=name]").getText();
    String itemPrice = $("[itemprop=price]").getText();
    String itemQuantity = "2";

    $$("dl dd ul li").get(0).$$("li input").get(0).click();
    $("input.qty-input").setValue(itemQuantity);
    $("input.add-to-cart-button").click();
    $("div.bar-notification.success").shouldBe(visible);
    $("span.cart-qty").shouldHave(text("(" + itemQuantity + ")")); // (2)
    $("a.ico-cart").click();

    $("a.product-name").shouldHave(text(itemName));

    String itemQuantityInCart = $("input.qty-input").getAttribute("value");
    assertEquals(itemQuantity, itemQuantityInCart);

    $("span.product-subtotal").shouldHave(text(String.valueOf(
        Float.parseFloat(itemPrice) * Float.parseFloat(itemQuantity))));
  }

  @Test
  void scrapeAvitoTeas() {
      open("https://www.avito.ru/brands/i304913095/items/all/dlya_doma_i_dachi?s=profile_search_show_all&sellerId=d1babdfb768697c591497afa514f2250");

      String itemSelector = ".iva-item-titleStep-kuovU a";
      Set<String> collectedItems = new LinkedHashSet<>();  // Сохраняет порядок + без дубликатов

      int previousSize = 0;
      int noNewItemsCount = 0;
      int maxAttempts = 5;  // Сколько раз пробуем, если новых нет

      while (noNewItemsCount < maxAttempts) {
        ElementsCollection elements = $$(itemSelector);

        // Собираем текст всех текущих элементов
        for (SelenideElement element : elements) {
          String text = element.getText();
          if (!text.isBlank()) {
            collectedItems.add(text);
          }
        }

        // Проверяем, появились ли новые
        if (collectedItems.size() == previousSize) {
          noNewItemsCount++;
        } else {
          noNewItemsCount = 0;
          previousSize = collectedItems.size();
        }

        // Скроллим к последнему элементу
        if (!elements.isEmpty()) {
          elements.last().scrollIntoView(true);
          Selenide.sleep(1000);  // Ждём подгрузки
        }

        System.out.println("Собрано: " + collectedItems.size());
      }

      System.out.println("\n=== Итого товаров: " + collectedItems.size() + " ===");
      collectedItems.forEach(System.out::println);
  }




  @Test
  void test() {
      int a = 10;
      double b = 3;

    System.out.println(a / b);
  }

}
