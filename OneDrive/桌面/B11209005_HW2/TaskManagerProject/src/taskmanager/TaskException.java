package taskmanager;

// 自定義 TaskException 類別，用來表示任務執行時的錯誤
public class TaskException extends Exception {
    // 建構子，接受錯誤訊息並傳遞給父類（Exception）
    public TaskException(String message) {
        super(message);
    }
}