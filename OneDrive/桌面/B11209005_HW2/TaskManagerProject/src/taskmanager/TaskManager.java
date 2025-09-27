package taskmanager;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;

// TaskManager 類別，用於管理和啟動任務，並記錄執行資訊到 tasklog.txt
public class TaskManager {
    private FileWriter fileWriter; // 用於寫入 tasklog.txt 檔案

    // 無參數建構子，預設使用 tasklog.txt 作為記錄檔案
    public TaskManager() {
        this("tasklog.txt");
    }

    // 帶檔案名稱的建構子，用於初始化檔案寫入
    public TaskManager(String filename) {
        try {
            // 打開 tasklog.txt，設定為追加模式（true 表示不覆蓋原有內容）
            fileWriter = new FileWriter(filename, true);
        } catch (IOException e) {
            // 如果檔案開啟失敗，印出錯誤訊息
            e.printStackTrace();
        }
    }

    // 添加任務並記錄執行資訊
    public void addTask(Task task) {
        // 創建一個新執行緒來執行任務
        Thread thread = new Thread() {
            public void run() {
                Date startTime = new Date(); // 記錄任務開始時間
                String status = "Success"; // 預設任務狀態為 Success
                try {
                    // 執行任務的 todo 方法
                    task.todo();
                } catch (TaskException ex) {
                    // 如果任務拋出 TaskException，記錄失敗狀態和錯誤訊息
                    status = "Failure: " + ex.getMessage();
                } finally {
                    Date endTime = new Date(); // 記錄任務結束時間
                    try {
                        // 將任務資訊寫入 tasklog.txt
                        fileWriter.write("Task start time: " + startTime + "\n");
                        fileWriter.write("Task end time: " + endTime + "\n");
                        fileWriter.write("Task status: " + status + "\n");
                        fileWriter.write("------------------------\n");
                        fileWriter.flush(); // 確保立即寫入檔案
                    } catch (IOException e) {
                        // 如果寫入檔案失敗，印出錯誤訊息
                        e.printStackTrace();
                    }
                }
            }
        };
        thread.start(); // 啟動執行緒
    }

    // 靜態方法：讓程式暫停指定毫秒數，轉換 InterruptedException 為 TaskException
    public static void pause(int msecs) throws TaskException {
        try {
            Thread.sleep(msecs); // 暫停指定毫秒數
        } catch (InterruptedException ex) {
            // 將 InterruptedException 轉換為 TaskException 保持一致性
            throw new TaskException("Task interrupted: " + ex.getMessage());
        }
    }

    // 關閉檔案寫入器以釋放資源
    public void close() {
        try {
            if (fileWriter != null) {
                fileWriter.close();
            }
        } catch (IOException e) {
            // 如果關閉失敗，印出錯誤訊息
            e.printStackTrace();
        }
    }

    // 主程式：測試 TaskManager 和不同類型的任務
    public static void main(String[] args) {
        // 創建 TaskManager 物件，指定記錄檔案為 tasklog.txt
        TaskManager manager = new TaskManager("tasklog.txt");

        // 測試任務 1：正常執行的倒數計時任務
        Task countdownTask = new Task() {
            @Override
            public void todo() throws TaskException {
                // 模擬 10 秒倒數計時
                for (int i = 10; i > 0; i--) {
                    System.out.println("Countdown: " + i);
                    pause(1000); // 暫停 1 秒
                }
                System.out.println("Happy New Year!");
            }
        };

        // 測試任務 2：會拋出 TaskException 的任務
        Task errorTask = new Task() {
            @Override
            public void todo() throws TaskException {
                System.out.println("Starting error task...");
                pause(2000); // 模擬 2 秒工作
                // 拋出 TaskException，表示任務失敗
                throw new TaskException("Simulated task failure");
            }
        };

        // 添加並啟動任務
        manager.addTask(countdownTask);
        try {
            // 等待 12 秒，確保第一個任務完成
            pause(12000);
            manager.addTask(errorTask);
        } catch (TaskException e) {
            e.printStackTrace();
        }

        // 關閉檔案寫入器
        manager.close();
    }
}