package taskmanager;

// 定義 Task 介面，規範所有任務必須實作的行為
public interface Task {
    // todo 方法代表任務的執行內容，可能拋出 TaskException
    void todo() throws TaskException;
}