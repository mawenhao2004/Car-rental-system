#!/usr/bin/env python3
"""DEPRECATED: repair scripts merged into db/51a_01.sql. Re-run init instead."""

from pathlib import Path


def u(text: str) -> str:
    return "CONVERT(UNHEX('" + text.encode("utf-8").hex() + "') USING utf8mb4)"


def main() -> None:
    lines = [
        "SET NAMES utf8mb4;",
        "USE `51a_01`;",
        "",
        "DELETE FROM `ae_dict`;",
    ]

    dict_rows = [
        ("vehicle_status", "待租", "0", 1, "车辆可租"),
        ("vehicle_status", "已租", "1", 2, "车辆租出中"),
        ("vehicle_status", "待调配", "2", 3, "等待调拨"),
        ("vehicle_status", "回港中", "3", 4, "车辆返店途中"),
        ("vehicle_status", "保养中", "4", 5, "内部保养状态，仅管理端可见"),
        ("vehicle_status", "事故待修", "5", 6, "内部事故维修状态，仅管理端可见"),
        ("vehicle_status", "停运", "6", 7, "内部停运状态，仅管理端可见"),
        ("remote_fee_price", "异地还车每公里单价(元)", "2.50", 1, "结算时按公里数计算"),
        ("order_status", "待支付", "0", 1, "下单未支付"),
        ("order_status", "待取车", "1", 2, "已支付待取车"),
        ("order_status", "租赁中", "2", 3, "用户已取车"),
        ("order_status", "待核验", "3", 4, "还车后待验车"),
        ("order_status", "已完成", "4", 5, "订单完成"),
        ("order_status", "已取消", "5", 6, "订单取消"),
        ("notice_status", "启用", "1", 1, "首页公告可见"),
        ("notice_status", "停用", "0", 2, "首页公告不可见"),
        ("portal_notice_limit", "首页公告显示条数", "2", 1, "首页默认展示 2 条公告"),
        ("system_maintenance_status", "系统维护状态", "0", 1, "0-运行中,1-维护中"),
    ]
    for dtype, label, value, sort_no, remark in dict_rows:
        lines.append(
            f"INSERT INTO `ae_dict` (`type`, `label`, `value`, `sort_no`, `remark`) VALUES "
            f"({u(dtype)}, {u(label)}, '{value}', {sort_no}, {u(remark)});"
        )
    lines.append("")

    lines.append("DELETE FROM `ae_notice`;")
    notices = [
        ("首页视觉优化已上线", "已完成首页入口卡片交互动效与浏览器适配优化。", "1", 1),
        ("店员地图联动功能可用", "店员端已接入高德地图 JS API，支持门店点位与库存联动展示。", "1", 2),
        ("公告维护功能开放", "管理员可在后台新增、编辑、启停公告并控制首页展示条数。", "1", 3),
        ("公告管理交互优化", "公告支持勾选展示、展示条数自动递增，列表已优化为紧凑布局。", "1", 4),
    ]
    for title, content, status, sort_no in notices:
        lines.append(
            f"INSERT INTO `ae_notice` (`title`, `content`, `status`, `sort_no`, `publish_time`) VALUES "
            f"({u(title)}, {u(content)}, '{status}', {sort_no}, NOW());"
        )
    lines.append("")

    stores = [
        (1, "浦东旗舰店", "李店长", "上海市", "上海市", "浦东新区", "上海市浦东新区世纪大道100号"),
        (2, "虹桥机场店", "赵店长", "上海市", "上海市", "闵行区", "上海市闵行区虹桥机场T2航站楼旁"),
        (3, "杭州西湖店", "陈店长", "浙江省", "杭州市", "西湖区", "杭州市西湖区曙光路88号"),
    ]
    for sid, sn, cn, p, c, d, a in stores:
        lines.append(
            f"UPDATE `ae_store` SET `store_name`={u(sn)}, `contact_name`={u(cn)}, "
            f"`province`={u(p)}, `city`={u(c)}, `district`={u(d)}, `address`={u(a)} WHERE `id`={sid};"
        )

    vehicles = [
        ("VH202604001", "沪A30401", "奔驰", "E级", "奔驰 E300L", "黑色", "商务热门车型"),
        ("VH202604002", "沪A30402", "宝马", "5系", "宝马 530Li", "白色", "当前已有订单占用"),
        ("VH202604003", "沪A30403", "奥迪", "A6L", "奥迪 A6L 45TFSI", "灰色", "机场门店可租"),
        ("VH202604004", "浙A30404", "保时捷", "Cayenne", "保时捷 Cayenne", "墨绿色", "待调配"),
        ("VH202604005", "沪A30405", "特斯拉", "Model Y", "特斯拉 Model Y 长续航", "银色", "回港途中"),
    ]
    for vn, plate, brand, series, model, color, remark in vehicles:
        lines.append(
            f"UPDATE `ae_vehicle` SET `plate_no`={u(plate)}, `brand`={u(brand)}, `series`={u(series)}, "
            f"`model_name`={u(model)}, `color`={u(color)}, `remark`={u(remark)} WHERE `vehicle_no`='{vn}';"
        )

    users = [
        (1, "系统管理员", "张管理员"),
        (2, "阿泽", "王泽"),
        (3, "小林", None),
    ]
    for uid, nick, real in users:
        if real:
            lines.append(
                f"UPDATE `ae_user` SET `nickname`={u(nick)}, `real_name`={u(real)} WHERE `id`={uid};"
            )
        else:
            lines.append(f"UPDATE `ae_user` SET `nickname`={u(nick)} WHERE `id`={uid};")

    out = Path(__file__).resolve().parent.parent / "db" / "legacy" / "repair_encoding_hex.sql"
    out.write_text("\n".join(lines) + "\n", encoding="ascii")
    print(f"Wrote {out}")


if __name__ == "__main__":
    main()
