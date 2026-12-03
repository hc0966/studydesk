package studydesk;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * 一个简单的 25 分钟番茄钟。
 * 倒计时放在单独的线程中，避免阻塞 Swing 界面。
 */
public class PomodoroPanel extends JPanel {

    private static final int TOTAL_SECONDS = 25 * 60;

    private final JLabel timeLabel = new JLabel("25:00", SwingConstants.CENTER);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JButton startButton = new JButton("开始");
    private final JButton pauseButton = new JButton("暂停");
    private final JButton resetButton = new JButton("重置");

    private Thread timerThread;
    private volatile boolean running = false;
    private volatile boolean paused = false;
    private int remainingSeconds = TOTAL_SECONDS;

    public PomodoroPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("番茄钟（25 分钟）"));
        setPreferredSize(new Dimension(0, 210));

        timeLabel.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 56));

        progressBar.setStringPainted(true);
        progressBar.setString("准备开始");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        buttonPanel.add(startButton);
        buttonPanel.add(pauseButton);
        buttonPanel.add(resetButton);

        add(progressBar, BorderLayout.NORTH);
        add(timeLabel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startTimer();
            }
        });

        pauseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pauseTimer();
            }
        });

        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetTimer();
            }
        });

        updateButtons();
    }

    private void startTimer() {
        if (running && !paused) {
            return;
        }

        if (remainingSeconds <= 0) {
            resetTimer();
        }

        if (running && paused) {
            paused = false;
            updateButtons();
            return;
        }

        running = true;
        paused = false;
        updateButtons();

        timerThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (running && remainingSeconds > 0) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        return;
                    }

                    if (!running) {
                        break;
                    }

                    if (!paused) {
                        remainingSeconds--;
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                updateDisplay();
                            }
                        });
                    }
                }

                if (remainingSeconds == 0) {
                    running = false;
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            updateDisplay();
                            updateButtons();
                            JOptionPane.showMessageDialog(
                                    PomodoroPanel.this,
                                    "25 分钟到了，起来活动一下吧！",
                                    "番茄钟",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        }
                    });
                }
            }
        });
        timerThread.start();
    }

    private void pauseTimer() {
        if (running) {
            paused = true;
            updateButtons();
        }
    }

    private void resetTimer() {
        running = false;
        paused = false;
        if (timerThread != null) {
            timerThread.interrupt();
        }
        remainingSeconds = TOTAL_SECONDS;
        updateDisplay();
        updateButtons();
    }

    public void stopTimer() {
        running = false;
        if (timerThread != null) {
            timerThread.interrupt();
        }
    }

    private void updateDisplay() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        timeLabel.setText(String.format("%02d:%02d", minutes, seconds));

        int percent = (TOTAL_SECONDS - remainingSeconds) * 100 / TOTAL_SECONDS;
        progressBar.setValue(percent);
        progressBar.setString("已完成 " + percent + "%");
    }

    private void updateButtons() {
        startButton.setText(paused ? "继续" : "开始");
        startButton.setEnabled(!running || paused);
        pauseButton.setEnabled(running && !paused);
        resetButton.setEnabled(true);
    }
}
