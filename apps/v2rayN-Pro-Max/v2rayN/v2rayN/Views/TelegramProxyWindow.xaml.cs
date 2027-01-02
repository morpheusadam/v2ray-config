using v2rayN.Common;

namespace v2rayN.Views;

public partial class TelegramProxyWindow
{
    public TelegramProxyWindow()
    {
        InitializeComponent();
        ViewModel ??= new TelegramProxyViewModel();
        btnCopyAll.Click += (_, _) => Copy(ViewModel?.Rows.Select(r => r.Link) ?? []);
        Closed += (_, _) => ViewModel?.Stop();
        KeyDown += (_, e) =>
        {
            if (e.Key == Key.Escape)
            {
                Close();
            }
        };
        this.WhenActivated(disposables =>
        {
            this.OneWayBind(ViewModel, vm => vm.Rows, v => v.lstRows.ItemsSource).DisposeWith(disposables);
            this.OneWayBind(ViewModel, vm => vm.Summary, v => v.txtSummary.Text).DisposeWith(disposables);
            this.BindCommand(ViewModel, vm => vm.TestCmd, v => v.btnTest).DisposeWith(disposables);
            _ = ViewModel?.StartAsync();
        });
    }

    private void Copy_Click(object sender, RoutedEventArgs e)
    {
        if ((sender as FrameworkElement)?.DataContext is TgRow row)
        {
            Copy([row.Link]);
        }
    }

    private void Copy(IEnumerable<string> links)
    {
        var list = links.ToList();
        if (list.Count > 0)
        {
            WindowsUtils.SetClipboardData(string.Join(Environment.NewLine, list));
            txtCopied.Text = list.Count == 1 ? "Copied." : $"{list.Count} links copied.";
        }
    }
}
