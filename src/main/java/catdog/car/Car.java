package catdog.car;

public interface Car {

  default void move() {
    System.out.println("Машина едет");
  }

  void changeTransmission();

}
