package day1201;

class MyThread extends Thread {

    public void run() {

        for (int i = 1; i <= 5; i++) {
            System.out.println("스레드 실행: " + i);
        }
    }
}

public class TreadEx {
    public static void main(String[] args) {
        MyThread t = new MyThread();

        t.start();

        for (int i = 1; i <= 5; i++) {
            System.out.println("메인 실행: " + i);
        }
    }

}
