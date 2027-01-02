using v2rayN.Desktop.Base;
using v2rayN.Desktop.Common;

namespace v2rayN.Desktop.Views;

public partial class TelegramProxyWindow : WindowBase<TelegramProxyViewModel>
{
    public TelegramProxyWindow()
    {
        InitializeComponent();
        ViewModel ??= new TelegramProxyViewModel();
        btnCopyAll.Click += async (_, _) => await Copy(ViewModel?.Rows.Select(r => r.Link) ?? []);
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

    private async void Copy_Click(object? sender, RoutedEventArgs e)
    {
        if ((sender as Control)?.DataContext is TgRow row)
        {
            await Copy([row.Link]);
        }
    }

    private async Task Copy(IEnumerable<string> links)
    {
        var list = links.ToList();
        if (list.Count > 0)
        {
            await AvaUtils.SetClipboardData(this, string.Join(Environment.NewLine, list));
            txtCopied.Text = list.Count == 1 ? "Copied." : $"{list.Count} links copied.";
        }
    }
}
