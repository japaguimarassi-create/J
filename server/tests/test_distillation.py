import pytest

torch = pytest.importorskip("torch")

from flyer.training.distillation import DistillationConfig, distillation_loss


def test_distillation_loss_returns_finite_components():
    student = torch.randn(2, 5, 259, requires_grad=True)
    teacher = torch.randn(2, 5, 259)
    ids = torch.tensor([[256, 10, 11, 257, 258], [256, 12, 13, 14, 257]])
    mask = ids.ne(258)
    loss, parts = distillation_loss(student, teacher, ids, mask)
    assert torch.isfinite(loss)
    assert torch.isfinite(parts["soft_loss"])
    assert torch.isfinite(parts["hard_loss"])
    loss.backward()
    assert student.grad is not None


def test_distillation_rejects_mismatched_teacher_output():
    student = torch.randn(1, 4, 259)
    teacher = torch.randn(1, 4, 258)
    ids = torch.tensor([[256, 10, 11, 257]])
    with pytest.raises(ValueError):
        distillation_loss(student, teacher, ids)


def test_distillation_rejects_empty_valid_target_batch():
    student = torch.randn(1, 3, 259)
    teacher = torch.randn(1, 3, 259)
    ids = torch.tensor([[256, 258, 258]])
    with pytest.raises(ValueError):
        distillation_loss(student, teacher, ids)
