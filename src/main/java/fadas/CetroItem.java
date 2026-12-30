package fadas;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class CetroItem extends Item {
    public CetroItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // lancar devolve true quando o poder é o feixe, que dura enquanto o botão estiver apertado.
        if (player instanceof ServerPlayer p && Poderes.lancar(p)) p.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity quem) { return 72000; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }

    @Override
    public void onUseTick(Level level, LivingEntity quem, ItemStack stack, int resta) {
        if (quem instanceof ServerPlayer p) Poderes.feixe(p, getUseDuration(stack, quem) - resta);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity quem, int resta) {
        if (quem instanceof ServerPlayer p) Poderes.fimDoFeixe(p);
    }
}
