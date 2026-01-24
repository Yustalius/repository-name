package catdog.car;

public class AutomaticCar implements Car {
  @Override
  public void changeTransmission() {
    System.out.println("Передача переключается автоматически");
  }
}
