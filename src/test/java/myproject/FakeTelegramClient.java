package myproject;

import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.groupadministration.SetChatPhoto;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.methods.send.SendAudio;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPaidMedia;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.send.SendSticker;
import org.telegram.telegrambots.meta.api.methods.send.SendVideo;
import org.telegram.telegrambots.meta.api.methods.send.SendVideoNote;
import org.telegram.telegrambots.meta.api.methods.send.SendVoice;
import org.telegram.telegrambots.meta.api.methods.stickers.AddStickerToSet;
import org.telegram.telegrambots.meta.api.methods.stickers.CreateNewStickerSet;
import org.telegram.telegrambots.meta.api.methods.stickers.ReplaceStickerInSet;
import org.telegram.telegrambots.meta.api.methods.stickers.SetStickerSetThumbnail;
import org.telegram.telegrambots.meta.api.methods.stickers.UploadStickerFile;
import org.telegram.telegrambots.meta.api.methods.updates.SetWebhook;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageMedia;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.InputStream;
import java.io.Serializable;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class FakeTelegramClient implements TelegramClient {
    private SendMessage lastSentMessage;

    @Override
    public <T extends Serializable, Method extends BotApiMethod<T>> T execute(Method method) {
        if (method instanceof SendMessage) {
            this.lastSentMessage = (SendMessage) method;
        }
        return null;
    }

    public SendMessage getLastSentMessage() {
        return lastSentMessage;
    }

	@Override
	public <T extends Serializable, Method extends BotApiMethod<T>> CompletableFuture<T> executeAsync(Method method)
			throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Message execute(SendDocument sendDocument) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Message execute(SendPhoto sendPhoto) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean execute(SetWebhook setWebhook) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Message execute(SendVideo sendVideo) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Message execute(SendVideoNote sendVideoNote) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Message execute(SendSticker sendSticker) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Message execute(SendAudio sendAudio) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Message execute(SendVoice sendVoice) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Message> execute(SendMediaGroup sendMediaGroup) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Message> execute(SendPaidMedia sendPaidMedia) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean execute(SetChatPhoto setChatPhoto) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean execute(AddStickerToSet addStickerToSet) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean execute(ReplaceStickerInSet replaceStickerInSet) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean execute(SetStickerSetThumbnail setStickerSetThumbnail) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean execute(CreateNewStickerSet createNewStickerSet) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public File execute(UploadStickerFile uploadStickerFile) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Serializable execute(EditMessageMedia editMessageMedia) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public java.io.File downloadFile(File file) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public InputStream downloadFileAsStream(File file) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Message execute(SendAnimation sendAnimation) throws TelegramApiException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Message> executeAsync(SendDocument sendDocument) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Message> executeAsync(SendPhoto sendPhoto) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Boolean> executeAsync(SetWebhook setWebhook) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Message> executeAsync(SendVideo sendVideo) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Message> executeAsync(SendVideoNote sendVideoNote) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Message> executeAsync(SendSticker sendSticker) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Message> executeAsync(SendAudio sendAudio) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Message> executeAsync(SendVoice sendVoice) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<List<Message>> executeAsync(SendMediaGroup sendMediaGroup) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<List<Message>> executeAsync(SendPaidMedia sendPaidMedia) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Boolean> executeAsync(SetChatPhoto setChatPhoto) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Boolean> executeAsync(AddStickerToSet addStickerToSet) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Boolean> executeAsync(ReplaceStickerInSet replaceStickerInSet) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Boolean> executeAsync(SetStickerSetThumbnail setStickerSetThumbnail) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Boolean> executeAsync(CreateNewStickerSet createNewStickerSet) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<File> executeAsync(UploadStickerFile uploadStickerFile) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Serializable> executeAsync(EditMessageMedia editMessageMedia) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<Message> executeAsync(SendAnimation sendAnimation) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<java.io.File> downloadFileAsync(File file) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public CompletableFuture<InputStream> downloadFileAsStreamAsync(File file) {
		// TODO Auto-generated method stub
		return null;
	}
}
