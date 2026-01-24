package catdog.car;

public class MechanicCar implements Car {
  @Override
  public void changeTransmission() {
    System.out.println("Вручную переключаем передачу");
  }
}
